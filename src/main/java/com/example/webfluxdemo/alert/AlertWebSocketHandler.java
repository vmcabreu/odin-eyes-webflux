package com.example.webfluxdemo.alert;

import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;

import com.example.webfluxdemo.model.WsEnvelope;
import com.example.webfluxdemo.presence.PresenceHub;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class AlertWebSocketHandler implements WebSocketHandler {

	private final AlertHub alertHub;
	private final PresenceHub presenceHub;
	private final ObjectMapper objectMapper;

	public AlertWebSocketHandler(AlertHub alertHub, PresenceHub presenceHub, ObjectMapper objectMapper) {
		this.alertHub = alertHub;
		this.presenceHub = presenceHub;
		this.objectMapper = objectMapper;
	}

	@Override
	public Mono<Void> handle(WebSocketSession session) {
		String sessionId = session.getId();
		presenceHub.join(sessionId, "anonymous");

		Flux<WebSocketMessage> alerts = alertHub.liveStream()
				.map(alert -> toMessage(session, alert));

		Flux<WebSocketMessage> presence = presenceHub.liveStream()
				.map(list -> toMessage(session, new WsEnvelope("PRESENCE", list)));

		Mono<Void> outbound = session.send(Flux.merge(alerts, presence));

		Mono<Void> inbound = session.receive()
				.doOnNext(message -> handleInbound(sessionId, message.getPayloadAsText()))
				.doFinally(signal -> presenceHub.leave(sessionId))
				.then();

		return Mono.zip(outbound, inbound).then();
	}

	private void handleInbound(String sessionId, String payload) {
		try {
			Map<String, Object> msg = objectMapper.readValue(payload, new TypeReference<>() {
			});
			Object type = msg.get("type");
			if ("HELLO".equals(type) && msg.get("operator") instanceof String operator) {
				presenceHub.rename(sessionId, operator);
			}
		}
		catch (Exception ignored) {
			
		}
	}

	private WebSocketMessage toMessage(WebSocketSession session, Object body) {
		try {
			return session.textMessage(objectMapper.writeValueAsString(body));
		}
		catch (JsonProcessingException ex) {
			throw new IllegalStateException("No se pudo serializar mensaje WS", ex);
		}
	}
}
