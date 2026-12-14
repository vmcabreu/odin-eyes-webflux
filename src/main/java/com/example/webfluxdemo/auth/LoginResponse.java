package com.example.webfluxdemo.auth;

public record LoginResponse(
		String token,
		String operator,
		String displayName,
		String role) {
}
