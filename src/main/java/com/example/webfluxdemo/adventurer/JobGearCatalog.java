package com.example.webfluxdemo.adventurer;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

final class JobGearCatalog {

	private JobGearCatalog() {
	}

	record Piece(String name, GearSlot slot) {
	}

	private static final Map<String, Map<GearSlot, List<String>>> BY_JOB = Map.ofEntries(
			entry("White Mage", Map.of(
					GearSlot.WEAPON, List.of("Bastón Lunar", "Cayado de Astraea", "Vara del Alba"),
					GearSlot.ARMOR, List.of("Toga del Alba", "Vestiduras de Éter", "Habito de Lumina"),
					GearSlot.ACCESSORY, List.of("Anillo de Curación", "Amuleto Sagrado", "Pendiente de Éter"),
					GearSlot.WAIST, List.of("Cinturón de Seda Lunar", "Faja del Sanador", "Correa de Astraea"))),
			entry("Scholar", Map.of(
					GearSlot.WEAPON, List.of("Códice de Nym", "Grimorio de Éter", "Tomo de Sharlayan"),
					GearSlot.ARMOR, List.of("Toga de Académico", "Vestes de Nym", "Habito de Sharlayan"),
					GearSlot.ACCESSORY, List.of("Anillo de Estrategia", "Amuleto de Hada", "Broche de Nym"),
					GearSlot.WAIST, List.of("Cinturón de Erudito", "Faja de Pergamino", "Correa de Nym"))),
			entry("Dragoon", Map.of(
					GearSlot.WEAPON, List.of("Lanza del Dragón", "Filo del Alba", "Pica de Ishgard"),
					GearSlot.ARMOR, List.of("Armadura de Dragoon", "Cota de escarchacero", "Placas de Wyvern"),
					GearSlot.ACCESSORY, List.of("Anillo del Salto", "Amuleto Dracónico", "Pendiente de Wyvern"),
					GearSlot.WAIST, List.of("Cinturón de Dragoon", "Faja de escarchacero", "Correa de Wyvern"))),
			entry("Ranger", Map.of(
					GearSlot.WEAPON, List.of("Arco del Crepúsculo", "Arco de Aetheria", "Ballesta del Claro"),
					GearSlot.ARMOR, List.of("Jubón de Hojas", "Cota de Ranger", "Armadura de Explorador"),
					GearSlot.ACCESSORY, List.of("Anillo del Acecho", "Amuleto del Bosque", "Pendiente de Pluma"),
					GearSlot.WAIST, List.of("Cinturón de Cuero", "Faja de Ranger", "Correa del Claro"))),
			entry("Guardian", Map.of(
					GearSlot.WEAPON, List.of("Espada de Baluarte", "Hoja de Hierro Negro", "Filo del Guardián"),
					GearSlot.ARMOR, List.of("Armadura de escarchacero", "Placas de Baluarte", "Cota del Guardián"),
					GearSlot.ACCESSORY, List.of("Anillo de Fortaleza", "Amuleto de Escudo", "Broche de Hierro"),
					GearSlot.WAIST, List.of("Cinturón de Placas", "Faja de Baluarte", "Correa de Hierro Negro"))),
			entry("Ninja", Map.of(
					GearSlot.WEAPON, List.of("Dagas de Sombra", "Kunai de Mira", "Filos de Ninja"),
					GearSlot.ARMOR, List.of("Gi de Sombra", "Armadura Ligera de Ninja", "Habito de Acecho"),
					GearSlot.ACCESSORY, List.of("Anillo Silencioso", "Amuleto de Humo", "Pendiente de Shuriken"),
					GearSlot.WAIST, List.of("Cinturón de Ninja", "Faja de Sombra", "Obi de Acecho"))));

	private static final Map<GearSlot, List<String>> FALLBACK = Map.of(
			GearSlot.WEAPON, List.of("Arma de Aventurero", "Hoja Improvisada"),
			GearSlot.ARMOR, List.of("Armadura de Aventurero", "Cota Improvisada"),
			GearSlot.ACCESSORY, List.of("Amuleto de Aventurero", "Anillo Improvisado"),
			GearSlot.WAIST, List.of("Cinturón de Aventurero", "Faja Improvisada"));

	static Piece roll(String className, GearSlot slot) {
		GearSlot target = slot == null ? randomSlot() : slot;
		List<String> names = namesFor(className, target);
		String name = names.get(ThreadLocalRandom.current().nextInt(names.size()));
		return new Piece(name, target);
	}

	static Piece starter(String className, GearSlot slot) {
		List<String> names = namesFor(className, slot);
		return new Piece(names.get(0), slot);
	}

	static GearSlot randomSlot() {
		GearSlot[] all = GearSlot.values();
		return all[ThreadLocalRandom.current().nextInt(all.length)];
	}

	static String rarityFor(int level, boolean legendaryBias) {
		if (legendaryBias || level >= 80) {
			return ThreadLocalRandom.current().nextInt(100) < 35 ? "Legendary" : "Epic";
		}
		if (level >= 50) {
			return ThreadLocalRandom.current().nextInt(100) < 55 ? "Epic" : "Rare";
		}
		if (level >= 30) {
			return ThreadLocalRandom.current().nextInt(100) < 60 ? "Rare" : "Common";
		}
		return "Common";
	}

	static int powerFor(int level, String rarity) {
		int base = Math.max(20, level * 4);
		return switch (rarity == null ? "Common" : rarity) {
			case "Legendary" -> base + 280 + ThreadLocalRandom.current().nextInt(80);
			case "Epic" -> base + 160 + ThreadLocalRandom.current().nextInt(60);
			case "Rare" -> base + 60 + ThreadLocalRandom.current().nextInt(40);
			default -> base + ThreadLocalRandom.current().nextInt(30);
		};
	}

	private static List<String> namesFor(String className, GearSlot slot) {
		String key = className == null ? "" : className.trim();
		Map<GearSlot, List<String>> job = BY_JOB.get(key);
		if (job == null) {
			String lower = key.toLowerCase(Locale.ROOT);
			job = BY_JOB.entrySet().stream()
					.filter(e -> e.getKey().toLowerCase(Locale.ROOT).equals(lower))
					.map(Map.Entry::getValue)
					.findFirst()
					.orElse(FALLBACK);
		}
		List<String> names = job.getOrDefault(slot, FALLBACK.get(slot));
		return names == null || names.isEmpty() ? List.of(slot.key()) : names;
	}

	private static Map.Entry<String, Map<GearSlot, List<String>>> entry(
			String job, Map<GearSlot, List<String>> pieces) {
		return Map.entry(job, pieces);
	}
}
