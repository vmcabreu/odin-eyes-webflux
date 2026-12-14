package com.example.webfluxdemo.model;

public record CreateAlertRequest(
		String severity,
		String message,
		String source,
		String service,
		String region) {
}
