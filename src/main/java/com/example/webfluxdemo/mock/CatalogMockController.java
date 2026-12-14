package com.example.webfluxdemo.mock;

import java.time.Duration;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.webfluxdemo.alert.ServiceCatalogClient.CatalogInfo;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/downstream/catalog")
public class CatalogMockController {

	private static final Map<String, CatalogInfo> CATALOG = Map.of(
			"progression", new CatalogInfo("progression", "liveops-rpg", "tier-0"),
			"dungeons", new CatalogInfo("dungeons", "content-team", "tier-0"),
			"raids", new CatalogInfo("raids", "raid-team", "tier-0"),
			"loot", new CatalogInfo("loot", "economy-team", "tier-1"),
			"economy", new CatalogInfo("economy", "economy-team", "tier-0"),
			"pvp", new CatalogInfo("pvp", "combat-team", "tier-1"),
			"quests", new CatalogInfo("quests", "narrative-team", "tier-2"),
			"social", new CatalogInfo("social", "community-team", "tier-2"),
			"crafting", new CatalogInfo("crafting", "systems-team", "tier-2"),
			"unknown", new CatalogInfo("unknown", "liveops-oncall", "tier-2"));

	@GetMapping("/services/{service}")
	public Mono<CatalogInfo> byService(@PathVariable String service) {
		CatalogInfo info = CATALOG.getOrDefault(
				service.toLowerCase(),
				new CatalogInfo(service, "liveops-oncall", "tier-2"));
		return Mono.just(info).delayElement(Duration.ofMillis(120));
	}
}
