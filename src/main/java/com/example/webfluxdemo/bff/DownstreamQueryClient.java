package com.example.webfluxdemo.bff;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.webfluxdemo.model.GameCharacter;
import com.example.webfluxdemo.model.LootItem;
import com.example.webfluxdemo.model.Player;

import reactor.core.publisher.Mono;

@Component
public class DownstreamQueryClient {

	private final WebClient webClient;

	public DownstreamQueryClient(WebClient downstreamWebClient) {
		this.webClient = downstreamWebClient;
	}

	public Mono<Player> getPlayer(String id) {
		return webClient.get()
				.uri("/downstream/players/{id}", id)
				.retrieve()
				.bodyToMono(Player.class);
	}

	public Mono<GameCharacter> getCharacter(String id) {
		return webClient.get()
				.uri("/downstream/characters/{id}", id)
				.retrieve()
				.bodyToMono(GameCharacter.class);
	}

	public Mono<LootItem> getLoot(String itemId) {
		return webClient.get()
				.uri("/downstream/loot/{itemId}", itemId)
				.retrieve()
				.bodyToMono(LootItem.class);
	}
}
