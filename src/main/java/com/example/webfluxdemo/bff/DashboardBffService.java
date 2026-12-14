package com.example.webfluxdemo.bff;

import org.springframework.stereotype.Service;

import com.example.webfluxdemo.model.DashboardView;
import com.example.webfluxdemo.model.GameCharacter;
import com.example.webfluxdemo.model.LootItem;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class DashboardBffService {

	private final DownstreamQueryClient queries;

	public DashboardBffService(DownstreamQueryClient queries) {
		this.queries = queries;
	}

	
	public Mono<DashboardView> buildDashboard(String characterId) {
		Mono<GameCharacter> characterMono = queries.getCharacter(characterId);

		return characterMono.flatMap(character -> {
			Mono<com.example.webfluxdemo.model.Player> playerMono = queries.getPlayer(character.playerId());

			Mono<java.util.List<LootItem>> lootMono = Flux.fromIterable(character.lootIds())
					.concatMap(queries::getLoot)
					.collectList();

			return Mono.zip(playerMono, lootMono)
					.map(tuple -> new DashboardView(tuple.getT1(), character, tuple.getT2()));
		});
	}
}
