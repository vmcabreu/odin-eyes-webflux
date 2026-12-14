package com.example.webfluxdemo.presence;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class PresenceHub {

	private final Map<String, OperatorPresence> operators = new ConcurrentHashMap<>();
	private final Sinks.Many<List<OperatorPresence>> sink = Sinks.many().replay().latest();

	public void join(String sessionId, String name) {
		operators.put(sessionId, new OperatorPresence(sessionId, sanitize(name), Instant.now()));
		publish();
	}

	public void rename(String sessionId, String name) {
		OperatorPresence current = operators.get(sessionId);
		if (current == null) {
			join(sessionId, name);
			return;
		}
		operators.put(sessionId, new OperatorPresence(sessionId, sanitize(name), current.joinedAt()));
		publish();
	}

	public void leave(String sessionId) {
		if (operators.remove(sessionId) != null) {
			publish();
		}
	}

	public List<OperatorPresence> snapshot() {
		return operators.values().stream()
				.sorted(Comparator.comparing(OperatorPresence::joinedAt))
				.toList();
	}

	public Flux<List<OperatorPresence>> liveStream() {
		return sink.asFlux();
	}

	private void publish() {
		sink.tryEmitNext(snapshot());
	}

	private static String sanitize(String name) {
		if (name == null || name.isBlank()) {
			return "anonymous";
		}
		return name.trim().substring(0, Math.min(name.trim().length(), 32));
	}
}
