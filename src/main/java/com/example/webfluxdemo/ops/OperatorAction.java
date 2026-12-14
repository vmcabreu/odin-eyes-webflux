package com.example.webfluxdemo.ops;

import java.time.Instant;

public record OperatorAction(
		String id,
		String operator,
		String action,
		String alertId,
		String alertMessage,
		String service,
		Instant at) {
}
