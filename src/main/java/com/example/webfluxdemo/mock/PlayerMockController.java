package com.example.webfluxdemo.mock;

import java.time.Duration;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.webfluxdemo.adventurer.LiveAdventurerRoster;
import com.example.webfluxdemo.model.Player;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/downstream/players")
public class PlayerMockController {

	private final LiveAdventurerRoster roster;

	public PlayerMockController(LiveAdventurerRoster roster) {
		this.roster = roster;
	}

	@GetMapping("/{id}")
	public Mono<Player> findById(@PathVariable String id) {
		return Mono.fromCallable(() -> {
					Player player = roster.findPlayer(id);
					if (player == null) {
						throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Player not found");
					}
					return player;
				})
				.delayElement(Duration.ofMillis(180));
	}
}
