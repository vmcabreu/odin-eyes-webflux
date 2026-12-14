package com.example.webfluxdemo.adventurer;

import java.time.Instant;

public record AdventurerSummary(
		String id,
		String name,
		String className,
		int level,
		String realm,
		long eventCount,
		Instant lastSeen,
		DutyStatus duty) {
}
