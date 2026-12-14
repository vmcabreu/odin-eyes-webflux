package com.example.webfluxdemo.ranking;

import java.util.List;

public record RankingsView(
		List<RankingEntry> bySystem,
		List<RankingEntry> byPlayer,
		long criticalOrHigh,
		long totalEvents) {
}
