package com.example.webfluxdemo.alert;

import java.time.Duration;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.webfluxdemo.model.Alert;

import reactor.core.publisher.Mono;

@Component
public class ServiceCatalogClient {

	private final WebClient webClient;

	public ServiceCatalogClient(WebClient downstreamWebClient) {
		this.webClient = downstreamWebClient;
	}

	public Mono<Alert> enrich(Alert alert) {
		return webClient.get()
				.uri("/downstream/catalog/services/{service}", alert.service())
				.retrieve()
				.bodyToMono(CatalogInfo.class)
				.timeout(Duration.ofMillis(800))
				.map(info -> new Alert(
						alert.id(),
						alert.severity(),
						"[%s · %s] %s".formatted(info.tier(), info.owner(), alert.message()),
						alert.source(),
						alert.service(),
						alert.region(),
						alert.status(),
						alert.acknowledgedBy(),
						alert.createdAt(),
						alert.updatedAt()))
				.onErrorReturn(alert);
	}

	public record CatalogInfo(String service, String owner, String tier) {
	}
}
