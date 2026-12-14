package com.example.webfluxdemo.model;

public record WebhookAlertRequest(
		String severity,
		String message,
		String source,
		String service,
		String region) {
}
