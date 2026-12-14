package com.example.webfluxdemo.adventurer;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.example.webfluxdemo.adventurer.JobGearCatalog.Piece;
import com.example.webfluxdemo.model.Alert;
import com.example.webfluxdemo.model.GameCharacter;
import com.example.webfluxdemo.model.LootItem;
import com.example.webfluxdemo.model.Player;

@Service
public class LiveAdventurerRoster {

	private static final Pattern AFTER_CATALOG = Pattern.compile("]\\s*([^\\[\\]·]+)\\s·\\s*(.+)");
	private static final Pattern PLAIN = Pattern.compile("^([^·]+)\\s·\\s*(.+)");
	private static final Pattern LEVEL = Pattern.compile("nivel\\s+(\\d+)", Pattern.CASE_INSENSITIVE);
	private static final Pattern MAX_LEVEL = Pattern.compile("nivel máximo\\s*\\((\\d+)\\)", Pattern.CASE_INSENSITIVE);
	private static final Pattern DROP = Pattern.compile("Drop legendario", Pattern.CASE_INSENSITIVE);
	private static final Pattern CRAFT = Pattern.compile("Craft maestro", Pattern.CASE_INSENSITIVE);
	private static final Pattern GEAR_PROG = Pattern.compile(
			"Equipo de progresi[oó]n|progresi[oó]n de equipo|equipo obtenido",
			Pattern.CASE_INSENSITIVE);
	private static final Pattern ENTER_DUNGEON = Pattern.compile(
			"Entrando en mazmorra:\\s*(.+)$", Pattern.CASE_INSENSITIVE);
	private static final Pattern ENTER_RAID = Pattern.compile(
			"Entrando en raid:\\s*(.+)$", Pattern.CASE_INSENSITIVE);
	private static final Pattern CLEAR_DUNGEON = Pattern.compile(
			"Mazmorra completada:\\s*(.+)$", Pattern.CASE_INSENSITIVE);
	private static final Pattern WIPE_RAID = Pattern.compile(
			"Wipe en raid\\s*[·:]\\s*(.+)$", Pattern.CASE_INSENSITIVE);
	private static final Pattern BOSS_CLEAR = Pattern.compile(
			"Jefe derrotado:\\s*(.+)$", Pattern.CASE_INSENSITIVE);

	private static final Map<String, Seed> SEEDS = Map.of(
			"Lyra_Moon", new Seed("Lyra Moonwhisper", "Aetheria", "Ranger", 24),
			"Thornaxe", new Seed("Thornaxe Ironvein", "Drakengar", "Guardian", 38),
			"Nyssa", new Seed("Nyssa Vale", "Lumina", "White Mage", 31),
			"KaelDrakes", new Seed("Kael Drakes", "Ishgard Reach", "Dragoon", 42),
			"MiraFox", new Seed("Mira Fox", "Gridania", "Ninja", 29),
			"RuneWalker", new Seed("Rune Walker", "Sharlayan", "Scholar", 35));

	private final ConcurrentHashMap<String, AdventurerState> adventurers = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<String, LootItem> lootIndex = new ConcurrentHashMap<>();
	private final AtomicLong lootSeq = new AtomicLong();

	public List<AdventurerSummary> listSeen() {
		return adventurers.values().stream()
				.map(AdventurerState::toSummary)
				.sorted(Comparator.comparing(AdventurerSummary::lastSeen).reversed())
				.toList();
	}

	public Player findPlayer(String playerId) {
		return adventurers.values().stream()
				.filter(a -> a.playerId().equals(playerId))
				.map(AdventurerState::toPlayer)
				.findFirst()
				.orElse(null);
	}

	public GameCharacter findCharacter(String characterId) {
		AdventurerState state = adventurers.get(characterId);
		return state == null ? null : state.toCharacter();
	}

	public LootItem findLoot(String itemId) {
		return lootIndex.get(itemId);
	}

	public Alert observe(Alert alert) {
		if (alert == null || alert.message() == null) {
			return alert;
		}
		ParsedEvent event = parse(alert.message());
		if (event == null) {
			return alert;
		}

		AdventurerState state = adventurers.computeIfAbsent(event.playerId(), this::create);
		state.touch();
		LootItem gained = apply(state, event.detail(), alert.service());
		if (gained == null) {
			return alert;
		}
		String detail = "Ha conseguido %s (%s · %s · i%d)".formatted(
				gained.name(),
				slotLabel(gained.slot()),
				gained.rarity(),
				gained.power());
		return alert.withMessage(rewritePlayerDetail(alert.message(), event.playerId(), detail));
	}

	private AdventurerState create(String id) {
		Seed seed = SEEDS.get(id);
		if (seed != null) {
			AdventurerState state = new AdventurerState(id, seed.displayName(), seed.realm(), seed.className(), seed.level());
			seedStarterGear(state);
			return state;
		}
		AdventurerState state = new AdventurerState(
				id,
				id.replace('_', ' '),
				"Unknown Realm",
				"Adventurer",
				20 + ThreadLocalRandom.current().nextInt(10));
		seedStarterGear(state);
		return state;
	}

	private void seedStarterGear(AdventurerState state) {
		for (GearSlot slot : GearSlot.values()) {
			Piece piece = JobGearCatalog.starter(state.className(), slot);
			String rarity = "Common";
			int power = JobGearCatalog.powerFor(state.level(), rarity);
			state.equip(registerLoot(state.id(), piece.name(), rarity, power, slot));
		}
	}

	private LootItem apply(AdventurerState state, String detail, String service) {
		Matcher max = MAX_LEVEL.matcher(detail);
		if (max.find()) {
			state.setLevel(Integer.parseInt(max.group(1)));
			return null;
		}

		Matcher level = LEVEL.matcher(detail);
		if (level.find()) {
			state.setLevel(Integer.parseInt(level.group(1)));
			return null;
		}

		if (DROP.matcher(detail).find() || "loot".equalsIgnoreCase(service) && detail.toLowerCase(Locale.ROOT).contains("drop")) {
			return equipFromCatalog(state, GearSlot.WEAPON, true);
		}

		if (CRAFT.matcher(detail).find() || "crafting".equalsIgnoreCase(service) && detail.toLowerCase(Locale.ROOT).contains("craft")) {
			return equipFromCatalog(state, GearSlot.ARMOR, false);
		}

		if (GEAR_PROG.matcher(detail).find()) {
			LootItem item = equipFromCatalog(state, JobGearCatalog.randomSlot(), false);
			state.bumpLevel(1);
			return item;
		}

		Matcher enterDungeon = ENTER_DUNGEON.matcher(detail);
		if (enterDungeon.find()) {
			state.setDuty(DutyStatus.KIND_DUNGEON, enterDungeon.group(1), DutyStatus.PHASE_IN_PROGRESS);
			return null;
		}

		Matcher enterRaid = ENTER_RAID.matcher(detail);
		if (enterRaid.find()) {
			state.setDuty(DutyStatus.KIND_RAID, enterRaid.group(1), DutyStatus.PHASE_IN_PROGRESS);
			return null;
		}

		Matcher clearDungeon = CLEAR_DUNGEON.matcher(detail);
		if (clearDungeon.find()) {
			state.setDuty(DutyStatus.KIND_DUNGEON, clearDungeon.group(1), DutyStatus.PHASE_CLEARED);
			state.bumpLevel(1);
			if (ThreadLocalRandom.current().nextInt(100) < 40) {
				return equipFromCatalog(state, JobGearCatalog.randomSlot(), false);
			}
			return null;
		}

		Matcher wipe = WIPE_RAID.matcher(detail);
		if (wipe.find()) {
			state.setDuty(DutyStatus.KIND_RAID, wipe.group(1), DutyStatus.PHASE_WIPED);
			return null;
		}

		Matcher boss = BOSS_CLEAR.matcher(detail);
		if (boss.find()) {
			DutyStatus current = state.duty();
			String name = current != null && DutyStatus.KIND_RAID.equals(current.kind())
					? current.name()
					: boss.group(1).trim();
			state.setDuty(DutyStatus.KIND_RAID, name, DutyStatus.PHASE_CLEARED);
			state.bumpLevel(1);
			if (ThreadLocalRandom.current().nextInt(100) < 55) {
				return equipFromCatalog(state, JobGearCatalog.randomSlot(), true);
			}
			return null;
		}

		if ("dungeons".equalsIgnoreCase(service) || "raids".equalsIgnoreCase(service)) {
			state.bumpLevel(1);
			if (ThreadLocalRandom.current().nextInt(100) < 40) {
				return equipFromCatalog(state, JobGearCatalog.randomSlot(), "raids".equalsIgnoreCase(service));
			}
			return null;
		}

		if ("progression".equalsIgnoreCase(service)) {
			state.bumpLevel(1);
			if (ThreadLocalRandom.current().nextInt(100) < 55) {
				return equipFromCatalog(state, JobGearCatalog.randomSlot(), false);
			}
			return null;
		}

		if ("pvp".equalsIgnoreCase(service)) {
			state.bumpLevel(1);
		}
		return null;
	}

	private LootItem equipFromCatalog(AdventurerState state, GearSlot slot, boolean legendaryBias) {
		Piece piece = JobGearCatalog.roll(state.className(), slot);
		String rarity = JobGearCatalog.rarityFor(state.level(), legendaryBias);
		int power = JobGearCatalog.powerFor(state.level(), rarity);
		LootItem item = registerLoot(state.id(), piece.name(), rarity, power, piece.slot());
		state.equip(item);
		return item;
	}

	private static String slotLabel(String slot) {
		return switch (slot == null ? "" : slot) {
			case "weapon" -> "Arma";
			case "armor" -> "Armadura";
			case "accessory" -> "Accesorio";
			case "waist" -> "Cinturón";
			default -> "Gear";
		};
	}

	private static String rewritePlayerDetail(String message, String playerId, String newDetail) {
		Matcher catalog = Pattern.compile("^(\\[[^\\]]+]\\s*)" + Pattern.quote(playerId) + "\\s·\\s*.+$").matcher(message);
		if (catalog.find()) {
			return catalog.group(1) + playerId + " · " + newDetail;
		}
		return playerId + " · " + newDetail;
	}

	private LootItem registerLoot(String ownerId, String name, String rarity, int power, GearSlot slot) {
		String itemId = "loot-" + ownerId + "-" + lootSeq.incrementAndGet();
		LootItem item = new LootItem(itemId, name, rarity, power, slot.key());
		lootIndex.put(itemId, item);
		return item;
	}

	private static ParsedEvent parse(String message) {
		String trimmed = message.trim();
		Matcher catalog = AFTER_CATALOG.matcher(trimmed);
		if (catalog.find()) {
			return new ParsedEvent(catalog.group(1).trim(), catalog.group(2).trim());
		}
		Matcher plain = PLAIN.matcher(trimmed);
		if (plain.find()) {
			return new ParsedEvent(plain.group(1).trim(), plain.group(2).trim());
		}
		return null;
	}

	private record Seed(String displayName, String realm, String className, int level) {
	}

	private record ParsedEvent(String playerId, String detail) {
		ParsedEvent {
			playerId = playerId == null ? "" : playerId.trim();
		}
	}
}
