package com.example.webfluxdemo.presence;

import java.time.Instant;

public record OperatorPresence(String sessionId, String name, Instant joinedAt) {
}
