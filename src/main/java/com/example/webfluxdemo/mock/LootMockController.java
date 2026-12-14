package com.example.webfluxdemo.mock;

import java.time.Duration;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.webfluxdemo.adventurer.LiveAdventurerRoster;
import com.example.webfluxdemo.model.LootItem;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/downstream/loot")
public class LootMockController {

	private static final Map<String, LootItem> FALLBACK = Map.of(
			"i1", new LootItem("i1", "Arco del Crepúsculo", "Epic", 410, "weapon"),
			"i2", new LootItem("i2", "Amuleto del Bosque", "Rare", 180, "accessory"),
			"i3", new LootItem("i3", "Armadura de escarchacero", "Legendary", 520, "armor"));

	private final LiveAdventurerRoster roster;

	public LootMockController(LiveAdventurerRoster roster) {
		this.roster = roster;
	}

	@GetMapping("/{itemId}")
	public Mono<LootItem> findById(@PathVariable String itemId) {
		return Mono.fromCallable(() -> {
					LootItem item = roster.findLoot(itemId);
					if (item == null) {
						item = FALLBACK.get(itemId);
					}
					if (item == null) {
						throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Loot not found");
					}
					return item;
				})
				.delayElement(Duration.ofMillis(140));
	}
}
