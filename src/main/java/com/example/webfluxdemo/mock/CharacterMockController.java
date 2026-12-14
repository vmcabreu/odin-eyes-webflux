package com.example.webfluxdemo.mock;

import java.time.Duration;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.webfluxdemo.adventurer.LiveAdventurerRoster;
import com.example.webfluxdemo.model.GameCharacter;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/downstream/characters")
public class CharacterMockController {

	private final LiveAdventurerRoster roster;

	public CharacterMockController(LiveAdventurerRoster roster) {
		this.roster = roster;
	}

	@GetMapping("/{id}")
	public Mono<GameCharacter> findById(@PathVariable String id) {
		return Mono.fromCallable(() -> {
					GameCharacter character = roster.findCharacter(id);
					if (character == null) {
						throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Character not found");
					}
					return character;
				})
				.delayElement(Duration.ofMillis(220));
	}
}
