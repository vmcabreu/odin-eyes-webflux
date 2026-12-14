package com.example.webfluxdemo.ops;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.springframework.stereotype.Component;

@Component
public class OperatorActionLog {

	private static final int MAX = 120;

	private final ConcurrentLinkedDeque<OperatorAction> actions = new ConcurrentLinkedDeque<>();

	public void record(String operator, String action, String alertId, String alertMessage, String service) {
		OperatorAction entry = new OperatorAction(
				UUID.randomUUID().toString(),
				operator == null || operator.isBlank() ? "operator" : operator.trim(),
				action,
				alertId,
				trim(alertMessage, 120),
				service,
				Instant.now());
		actions.addFirst(entry);
		while (actions.size() > MAX) {
			actions.removeLast();
		}
	}

	public List<OperatorAction> recent() {
		return List.copyOf(new ArrayList<>(actions));
	}

	public List<OperatorAction> byOperator(String operator) {
		if (operator == null || operator.isBlank()) {
			return recent();
		}
		String key = operator.trim();
		return actions.stream().filter(a -> key.equalsIgnoreCase(a.operator())).toList();
	}

	private static String trim(String value, int max) {
		if (value == null) {
			return "";
		}
		String t = value.trim();
		return t.length() <= max ? t : t.substring(0, max - 1) + "…";
	}
}
