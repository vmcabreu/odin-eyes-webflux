package com.example.webfluxdemo.adventurer;

import java.time.Instant;

public record DutyStatus(String kind, String name, String phase, Instant updatedAt) {

	public static final String KIND_DUNGEON = "dungeon";
	public static final String KIND_RAID = "raid";
	public static final String PHASE_IN_PROGRESS = "in_progress";
	public static final String PHASE_CLEARED = "cleared";
	public static final String PHASE_WIPED = "wiped";
}
