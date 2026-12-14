package com.example.webfluxdemo.bff;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.webfluxdemo.adventurer.AdventurerSummary;
import com.example.webfluxdemo.adventurer.LiveAdventurerRoster;
import com.example.webfluxdemo.model.DashboardView;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/bff")
public class DashboardBffController {

	private final DashboardBffService dashboardBffService;
	private final LiveAdventurerRoster roster;

	public DashboardBffController(DashboardBffService dashboardBffService, LiveAdventurerRoster roster) {
		this.dashboardBffService = dashboardBffService;
		this.roster = roster;
	}

	@GetMapping("/adventurers")
	public Mono<List<AdventurerSummary>> adventurers() {
		return Mono.fromCallable(roster::listSeen);
	}

	@GetMapping("/characters/{characterId}")
	public Mono<DashboardView> characterDashboard(@PathVariable String characterId) {
		return dashboardBffService.buildDashboard(characterId);
	}
}
