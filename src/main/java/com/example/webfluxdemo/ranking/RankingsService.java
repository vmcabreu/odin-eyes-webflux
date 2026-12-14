package com.example.webfluxdemo.ranking;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.example.webfluxdemo.alert.AlertHub;
import com.example.webfluxdemo.model.Alert;

import reactor.core.publisher.Mono;

@Service
public class RankingsService {

	
	private static final Pattern PLAYER = Pattern.compile("]\\s*([^\\[\\]·]+)\\s·");

	private final AlertHub alertHub;

	public RankingsService(AlertHub alertHub) {
		this.alertHub = alertHub;
	}

	public Mono<RankingsView> current() {
		return Mono.fromCallable(() -> {
			List<Alert> alerts = alertHub.snapshot();
			Map<String, Long> systems = new HashMap<>();
			Map<String, Long> players = new HashMap<>();
			long critical = 0;

			for (Alert alert : alerts) {
				systems.merge(alert.service() == null ? "unknown" : alert.service(), 1L, Long::sum);
				String player = extractPlayer(alert.message());
				if (player != null) {
					players.merge(player, 1L, Long::sum);
				}
				if ("CRITICAL".equalsIgnoreCase(alert.severity()) || "HIGH".equalsIgnoreCase(alert.severity())) {
					critical++;
				}
			}

			return new RankingsView(
					top(systems, 6),
					top(players, 6),
					critical,
					alerts.size());
		});
	}

	private static List<RankingEntry> top(Map<String, Long> map, int limit) {
		return map.entrySet().stream()
				.sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
						.thenComparing(Map.Entry.comparingByKey()))
				.limit(limit)
				.map(e -> new RankingEntry(e.getKey(), e.getValue()))
				.toList();
	}

	private static String extractPlayer(String message) {
		if (message == null) {
			return null;
		}
		Matcher matcher = PLAYER.matcher(message.trim());
		if (!matcher.find()) {
			return null;
		}
		return matcher.group(1).trim();
	}
}
