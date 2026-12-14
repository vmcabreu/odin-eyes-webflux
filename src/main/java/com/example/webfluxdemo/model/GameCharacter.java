package com.example.webfluxdemo.model;

import java.util.List;

public record GameCharacter(
		String id,
		String playerId,
		String className,
		int level,
		List<String> lootIds) {
}
