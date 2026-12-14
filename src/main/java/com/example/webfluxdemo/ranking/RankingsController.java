package com.example.webfluxdemo.ranking;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/rankings")
public class RankingsController {

	private final RankingsService rankingsService;

	public RankingsController(RankingsService rankingsService) {
		this.rankingsService = rankingsService;
	}

	@GetMapping
	public Mono<RankingsView> rankings() {
		return rankingsService.current();
	}
}
