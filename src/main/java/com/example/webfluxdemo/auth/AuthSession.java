package com.example.webfluxdemo.auth;

import java.time.Instant;

public record AuthSession(
		String token,
		String username,
		String operator,
		String displayName,
		String role,
		Instant expiresAt) {

	public boolean expired(Instant now) {
		return expiresAt.isBefore(now);
	}
}
