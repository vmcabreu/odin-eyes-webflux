package com.example.webfluxdemo;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.webfluxdemo.adventurer.LiveAdventurerRoster;
import com.example.webfluxdemo.alert.AlertHub;
import com.example.webfluxdemo.alert.AlertService;
import com.example.webfluxdemo.alert.ServiceCatalogClient;
import com.example.webfluxdemo.model.Alert;
import com.example.webfluxdemo.model.CreateAlertRequest;
import com.example.webfluxdemo.ops.OperatorActionLog;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

	@Mock
	ServiceCatalogClient catalogClient;

	@Test
	void ingestAcknowledgeAndStats() {
		when(catalogClient.enrich(any(Alert.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

		AlertService service = new AlertService(
				new AlertHub(), catalogClient, new LiveAdventurerRoster(), new OperatorActionLog());

		StepVerifier.create(
						service.ingestInternal(new CreateAlertRequest(
										"HIGH",
										"Nivel máximo alcanzado",
										"progression-service",
										"progression",
										"eu-west-1"))
								.flatMap(saved -> service.acknowledge(saved.id(), "liveops-mira"))
								.flatMap(ack -> service.stats()))
				.expectNextMatches(stats -> stats.open() == 0 && stats.acknowledged() == 1 && stats.total() == 1)
				.verifyComplete();
	}
}
