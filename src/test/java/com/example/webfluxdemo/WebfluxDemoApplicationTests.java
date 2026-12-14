package com.example.webfluxdemo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.example.webfluxdemo.model.Alert;

@SpringBootTest(
		webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
		properties = {
				"server.port=8089",
				"app.downstream.base-url=http://localhost:8089",
				"app.webhook.api-key=test-key"
		})
class WebfluxDemoApplicationTests {

	@Autowired
	private WebTestClient webTestClient;

	@Test
	void bffAggregatesPlayerCharacterLoot() {
		webTestClient.get()
				.uri("/api/bff/characters/c1")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.player.name").isEqualTo("Lyra Moonwhisper")
				.jsonPath("$.character.className").isEqualTo("Ranger")
				.jsonPath("$.loot.length()").isEqualTo(2);
	}

	@Test
	void webhookRequiresApiKey() {
		webTestClient.post()
				.uri("/api/webhooks/alerts")
				.bodyValue("""
						{"severity":"INFO","message":"Level up","source":"progression-service","service":"progression","region":"eu-west-1"}
						""")
				.header("Content-Type", "application/json")
				.exchange()
				.expectStatus().isUnauthorized();
	}

	@Test
	void webhookIngestAndAck() {
		Alert created = webTestClient.post()
				.uri("/api/webhooks/alerts")
				.header("X-Api-Key", "test-key")
				.header("Content-Type", "application/json")
				.bodyValue("""
						{"severity":"HIGH","message":"Nivel máximo","source":"progression-service","service":"progression","region":"eu-west-1"}
						""")
				.exchange()
				.expectStatus().isAccepted()
				.expectBody(Alert.class)
				.returnResult()
				.getResponseBody();

		webTestClient.post()
				.uri("/api/alerts/{id}/ack", created.id())
				.header("Content-Type", "application/json")
				.bodyValue("""
						{"operator":"liveops-mira"}
						""")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.status").isEqualTo("ACKNOWLEDGED")
				.jsonPath("$.acknowledgedBy").isEqualTo("liveops-mira");
	}
}
