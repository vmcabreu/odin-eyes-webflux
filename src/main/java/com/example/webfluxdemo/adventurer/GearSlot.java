package com.example.webfluxdemo.adventurer;

import java.util.Locale;

enum GearSlot {
	WEAPON("weapon"),
	ARMOR("armor"),
	ACCESSORY("accessory"),
	WAIST("waist");

	private final String key;

	GearSlot(String key) {
		this.key = key;
	}

	String key() {
		return key;
	}

	static GearSlot fromKey(String raw) {
		if (raw == null || raw.isBlank()) {
			return null;
		}
		String k = raw.trim().toLowerCase(Locale.ROOT);
		for (GearSlot slot : values()) {
			if (slot.key.equals(k)) {
				return slot;
			}
		}
		return null;
	}
}
