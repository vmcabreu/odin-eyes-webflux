package com.example.webfluxdemo.alert;

import java.time.Instant;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.webfluxdemo.adventurer.LiveAdventurerRoster;
import com.example.webfluxdemo.model.Alert;
import com.example.webfluxdemo.model.AlertStats;
import com.example.webfluxdemo.model.AlertStatus;
import com.example.webfluxdemo.model.CreateAlertRequest;
import com.example.webfluxdemo.model.WebhookAlertRequest;
import com.example.webfluxdemo.ops.OperatorActionLog;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class AlertService {

	private final AlertHub alertHub;
	private final ServiceCatalogClient catalogClient;
	private final LiveAdventurerRoster roster;
	private final OperatorActionLog actionLog;

	public AlertService(
			AlertHub alertHub,
			ServiceCatalogClient catalogClient,
			LiveAdventurerRoster roster,
			OperatorActionLog actionLog) {
		this.alertHub = alertHub;
		this.catalogClient = catalogClient;
		this.roster = roster;
		this.actionLog = actionLog;
	}

	public Mono<Alert> ingestWebhook(WebhookAlertRequest request) {
		return ingest(
				request.severity(),
				request.message(),
				request.source(),
				request.service(),
				request.region());
	}

	public Mono<Alert> ingestInternal(CreateAlertRequest request) {
		return ingest(
				request.severity(),
				request.message(),
				request.source(),
				request.service(),
				request.region());
	}

	private Mono<Alert> ingest(
			String severity,
			String message,
			String source,
			String service,
			String region) {
		String safeSeverity = severity == null || severity.isBlank() ? "INFO" : severity.toUpperCase();
		String safeMessage = message == null ? "" : message;
		String safeSource = source == null || source.isBlank() ? "game-telemetry" : source;
		String safeService = service == null || service.isBlank() ? "unknown" : service;
		String safeRegion = region == null || region.isBlank() ? "eu-west-1" : region;
		Instant now = Instant.now();

		Alert draft = new Alert(
				UUID.randomUUID().toString(),
				safeSeverity,
				safeMessage,
				safeSource,
				safeService,
				safeRegion,
				AlertStatus.OPEN,
				null,
				now,
				now);

		
		return catalogClient.enrich(draft)
				.map(roster::observe)
				.map(alertHub::upsert);
	}

	public Mono<Alert> acknowledge(String id, String operator) {
		String who = operator == null || operator.isBlank() ? "operator" : operator.trim();
		return alertHub.findByIdMono(id)
				.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found")))
				.map(alert -> {
					if (alert.status() == AlertStatus.RESOLVED) {
						throw new ResponseStatusException(HttpStatus.CONFLICT, "Alert already resolved");
					}
					return alert.acknowledge(who);
				})
				.map(alertHub::upsert)
				.doOnNext(a -> actionLog.record(who, "ACK", a.id(), a.message(), a.service()));
	}

	public Mono<Alert> resolve(String id, String operator) {
		String who = operator == null || operator.isBlank() ? "operator" : operator.trim();
		return alertHub.findByIdMono(id)
				.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found")))
				.map(alert -> alert.resolve(who))
				.map(alertHub::upsert)
				.doOnNext(a -> actionLog.record(who, "RESOLVE", a.id(), a.message(), a.service()));
	}

	public Flux<Alert> findAll() {
		return alertHub.history();
	}

	public Flux<Alert> streamForOperators() {
		return alertHub.liveStream();
	}

	public Mono<AlertStats> stats() {
		return Mono.fromCallable(alertHub::stats);
	}
}
