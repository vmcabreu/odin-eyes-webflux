package com.example.webfluxdemo.simulator;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.example.webfluxdemo.alert.AlertService;
import com.example.webfluxdemo.model.WebhookAlertRequest;

import jakarta.annotation.PreDestroy;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class AlertTrafficSimulator {

	private static final Logger log = LoggerFactory.getLogger(AlertTrafficSimulator.class);

	private static final List<WebhookAlertRequest> TEMPLATES = List.of(
			new WebhookAlertRequest("INFO", "Ha subido al nivel 24", "progression-service", "progression", "eu-west-1"),
			new WebhookAlertRequest("INFO", "Ha subido al nivel 37", "progression-service", "progression", "eu-west-1"),
			new WebhookAlertRequest("HIGH", "Ha alcanzado el nivel máximo (60)", "progression-service", "progression", "eu-west-1"),
			new WebhookAlertRequest("MEDIUM", "Equipo de progresión obtenido", "progression-service", "progression", "eu-west-1"),
			new WebhookAlertRequest("HIGH", "Progresión de equipo: pieza coherente con el Job", "progression-service", "progression", "eu-west-1"),
			new WebhookAlertRequest("INFO", "Entrando en mazmorra: Cripta de las Sombras", "dungeon-service", "dungeons", "eu-west-1"),
			new WebhookAlertRequest("INFO", "Entrando en mazmorra: Minas de Hierro Negro", "dungeon-service", "dungeons", "eu-central-1"),
			new WebhookAlertRequest("INFO", "Entrando en raid: Trono del Eclipse (HM)", "raid-service", "raids", "eu-west-1"),
			new WebhookAlertRequest("MEDIUM", "Mazmorra completada: Cripta de las Sombras", "dungeon-service", "dungeons", "eu-west-1"),
			new WebhookAlertRequest("MEDIUM", "Mazmorra completada: Minas de Hierro Negro", "dungeon-service", "dungeons", "eu-central-1"),
			new WebhookAlertRequest("HIGH", "Jefe derrotado: Archilich Vael'thur", "raid-service", "raids", "eu-west-1"),
			new WebhookAlertRequest("CRITICAL", "Wipe en raid · Trono del Eclipse (HM)", "raid-service", "raids", "eu-west-1"),
			new WebhookAlertRequest("HIGH", "Drop legendario obtenido", "loot-service", "loot", "eu-west-1"),
			new WebhookAlertRequest("MEDIUM", "Logro desbloqueado: Explorador de Aetheria", "achievement-service", "progression", "eu-west-1"),
			new WebhookAlertRequest("INFO", "Misión épica completada: El pacto del dragón", "quest-service", "quests", "eu-west-1"),
			new WebhookAlertRequest("CRITICAL", "Anomalía económica: inflación de oro +40%", "economy-service", "economy", "eu-west-1"),
			new WebhookAlertRequest("HIGH", "PvP: racha de 12 victorias en Arena", "pvp-service", "pvp", "eu-central-1"),
			new WebhookAlertRequest("INFO", "Gremio fundado: Compañía del Cuervo", "guild-service", "social", "eu-west-1"),
			new WebhookAlertRequest("MEDIUM", "Craft maestro de armadura", "crafting-service", "crafting", "eu-west-1"));

	private final AlertService alertService;
	private final AtomicBoolean running = new AtomicBoolean(false);
	private final AtomicLong emitted = new AtomicLong();
	private Disposable subscription;

	public AlertTrafficSimulator(AlertService alertService) {
		this.alertService = alertService;
	}

	public synchronized SimulatorStatus start() {
		if (running.get()) {
			return status();
		}

		running.set(true);
		subscription = Flux.interval(Duration.ofSeconds(2), Duration.ofSeconds(3))
				.takeWhile(tick -> running.get())
				.concatMap(tick -> emitBurst())
				.subscribeOn(Schedulers.boundedElastic())
				.subscribe(
						unused -> {
						},
						err -> {
							log.warn("Simulator error: {}", err.toString());
							running.set(false);
						});

		log.info("Game live-ops simulator started");
		return status();
	}

	public synchronized SimulatorStatus stop() {
		running.set(false);
		if (subscription != null) {
			subscription.dispose();
			subscription = null;
		}
		log.info("Game live-ops simulator stopped");
		return status();
	}

	public SimulatorStatus status() {
		return new SimulatorStatus(running.get(), emitted.get());
	}

	private Mono<Void> emitBurst() {
		int size = ThreadLocalRandom.current().nextInt(1, 4);
		String[] players = {"Lyra_Moon", "Thornaxe", "Nyssa", "KaelDrakes", "MiraFox", "RuneWalker"};
		return Flux.range(0, size)
				.concatMap(i -> {
					WebhookAlertRequest template = TEMPLATES.get(
							ThreadLocalRandom.current().nextInt(TEMPLATES.size()));
					String player = players[ThreadLocalRandom.current().nextInt(players.length)];
					WebhookAlertRequest payload = new WebhookAlertRequest(
							template.severity(),
							player + " · " + template.message(),
							template.source(),
							template.service(),
							template.region());
					return alertService.ingestWebhook(payload)
							.doOnSuccess(a -> emitted.incrementAndGet());
				})
				.then();
	}

	@PreDestroy
	void shutdown() {
		stop();
	}

	public record SimulatorStatus(boolean running, long emitted) {
	}
}
