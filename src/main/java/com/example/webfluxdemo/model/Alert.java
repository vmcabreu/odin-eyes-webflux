package com.example.webfluxdemo.model;

import java.time.Instant;

public record Alert(
		String id,
		String severity,
		String message,
		String source,
		String service,
		String region,
		AlertStatus status,
		String acknowledgedBy,
		Instant createdAt,
		Instant updatedAt) {

	public Alert acknowledge(String operator) {
		return new Alert(
				id,
				severity,
				message,
				source,
				service,
				region,
				AlertStatus.ACKNOWLEDGED,
				operator,
				createdAt,
				Instant.now());
	}

	public Alert resolve(String operator) {
		return new Alert(
				id,
				severity,
				message,
				source,
				service,
				region,
				AlertStatus.RESOLVED,
				operator != null ? operator : acknowledgedBy,
				createdAt,
				Instant.now());
	}

	public Alert withMessage(String nextMessage) {
		return new Alert(
				id,
				severity,
				nextMessage,
				source,
				service,
				region,
				status,
				acknowledgedBy,
				createdAt,
				updatedAt);
	}
}
