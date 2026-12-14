package com.example.webfluxdemo.adventurer;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.example.webfluxdemo.model.GameCharacter;
import com.example.webfluxdemo.model.LootItem;
import com.example.webfluxdemo.model.Player;

final class AdventurerState {

	private final String id;
	private final String playerId;
	private final String displayName;
	private final String realm;
	private final String className;
	private final EnumMap<GearSlot, LootItem> equipped = new EnumMap<>(GearSlot.class);
	private volatile int level;
	private volatile long eventCount;
	private volatile Instant lastSeen;
	private volatile DutyStatus duty;

	AdventurerState(String id, String displayName, String realm, String className, int level) {
		this.id = id;
		this.playerId = "p-" + id;
		this.displayName = displayName;
		this.realm = realm;
		this.className = className;
		this.level = level;
		this.eventCount = 0;
		this.lastSeen = Instant.now();
	}

	String id() {
		return id;
	}

	String playerId() {
		return playerId;
	}

	String className() {
		return className;
	}

	int level() {
		return level;
	}

	synchronized void touch() {
		eventCount++;
		lastSeen = Instant.now();
	}

	synchronized void setLevel(int next) {
		if (next > level) {
			level = next;
		}
	}

	synchronized void bumpLevel(int delta) {
		level = Math.min(90, level + Math.max(1, delta));
	}

	synchronized void setDuty(String kind, String name, String phase) {
		String safeName = name == null || name.isBlank() ? "Unknown Duty" : name.trim();
		duty = new DutyStatus(kind, safeName, phase, Instant.now());
	}

	DutyStatus duty() {
		return duty;
	}

	
	synchronized void equip(LootItem item) {
		if (item == null) {
			return;
		}
		GearSlot slot = GearSlot.fromKey(item.slot());
		if (slot == null) {
			slot = GearSlot.ACCESSORY;
		}
		equipped.put(slot, item);
	}

	Player toPlayer() {
		return new Player(playerId, displayName, realm);
	}

	GameCharacter toCharacter() {
		List<String> lootIds = lootSnapshot().stream().map(LootItem::itemId).toList();
		return new GameCharacter(id, playerId, className, level, lootIds);
	}

	
	List<LootItem> lootSnapshot() {
		List<LootItem> ordered = new ArrayList<>(GearSlot.values().length);
		for (GearSlot slot : GearSlot.values()) {
			LootItem item = equipped.get(slot);
			if (item != null) {
				ordered.add(item);
			}
		}
		return List.copyOf(ordered);
	}

	AdventurerSummary toSummary() {
		return new AdventurerSummary(id, displayName, className, level, realm, eventCount, lastSeen, duty);
	}

	Map<GearSlot, LootItem> equippedView() {
		return Map.copyOf(equipped);
	}
}
