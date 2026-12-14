package com.example.webfluxdemo.model;

import java.util.List;

public record DashboardView(Player player, GameCharacter character, List<LootItem> loot) {
}
