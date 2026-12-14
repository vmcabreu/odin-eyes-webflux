package com.example.webfluxdemo.alert;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.example.webfluxdemo.model.Alert;
import com.example.webfluxdemo.model.AlertStats;
import com.example.webfluxdemo.model.AlertStatus;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

@Component
public class AlertHub {

	private final Map<String, Alert> alerts = new ConcurrentHashMap<>();
	private final Sinks.Many<Alert> sink = Sinks.many().replay().limit(256);

	public Alert upsert(Alert alert) {
		alerts.put(alert.id(), alert);
		Sinks.EmitResult result = sink.tryEmitNext(alert);
		if (result.isFailure()) {
			throw new IllegalStateException("No se pudo emitir alerta: " + result);
		}
		return alert;
	}

	public Optional<Alert> findById(String id) {
		return Optional.ofNullable(alerts.get(id));
	}

	public Mono<Alert> findByIdMono(String id) {
		return Mono.justOrEmpty(findById(id));
	}

	public Flux<Alert> history() {
		return Flux.fromIterable(alerts.values())
				.sort(Comparator.comparing(Alert::createdAt).reversed());
	}

	public Flux<Alert> liveStream() {
		return sink.asFlux();
	}

	public AlertStats stats() {
		long open = 0;
		long acknowledged = 0;
		long resolved = 0;
		long criticalOpen = 0;

		for (Alert alert : alerts.values()) {
			switch (alert.status()) {
				case OPEN -> {
					open++;
					if ("CRITICAL".equalsIgnoreCase(alert.severity()) || "HIGH".equalsIgnoreCase(alert.severity())) {
						criticalOpen++;
					}
				}
				case ACKNOWLEDGED -> acknowledged++;
				case RESOLVED -> resolved++;
			}
		}

		return new AlertStats(open, acknowledged, resolved, criticalOpen, alerts.size());
	}

	public List<Alert> snapshot() {
		return new ArrayList<>(alerts.values());
	}
}
