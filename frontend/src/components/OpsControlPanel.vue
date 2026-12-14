<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { fetchAdventurers, fetchDashboard } from '../api/backend'
import FeedIcon from './FeedIcon.vue'

const adventurers = ref([])
const characterId = ref('')
const dashboard = ref(null)
const dashError = ref(null)
const dashLoading = ref(false)
const autoBff = ref(true)
const menuOpen = ref(false)
const tipSlot = ref(null)
let bffTimer
let rosterTimer

const characters = computed(() =>
  adventurers.value.map((a) => ({
    id: a.id,
    label: `${a.name} · ${a.className} · Lv.${a.level}`,
    level: a.level,
    eventCount: a.eventCount,
  })),
)

const selectedLabel = computed(() => {
  const hit = characters.value.find((c) => c.id === characterId.value)
  if (hit) return hit.label
  return characterId.value || 'Esperando aventureros…'
})

function selectCharacter(id) {
  characterId.value = id
  menuOpen.value = false
}

const GEAR_SLOTS = [
  { key: 'weapon', label: 'Arma', icon: 'weapon' },
  { key: 'armor', label: 'Armadura', icon: 'armor' },
  { key: 'accessory', label: 'Accesorio', icon: 'accessory' },
  { key: 'waist', label: 'Cinturón', icon: 'waist' },
]

const JOB_ICONS = {
  'White Mage': 'job-whm',
  Scholar: 'job-sch',
  Dragoon: 'job-drg',
  Ranger: 'job-rng',
  Guardian: 'job-gdn',
  Ninja: 'job-nin',
}

function jobIcon(className) {
  return JOB_ICONS[className] || 'job-adv'
}

const gearRows = computed(() => {
  const bySlot = new Map()
  for (const item of dashboard.value?.loot || []) {
    const slot = (item.slot || '').toLowerCase()
    if (slot) bySlot.set(slot, item)
  }
  return GEAR_SLOTS.map((slot) => ({
    ...slot,
    item: bySlot.get(slot.key) || null,
  }))
})

function toggleTip(slotKey) {
  tipSlot.value = tipSlot.value === slotKey ? null : slotKey
}

function gearStats(item) {
  if (!item) return []
  const p = Number(item.power) || 0
  const rare = (item.rarity || 'Common').toLowerCase()
  const mult = rare === 'legendary' ? 1.35 : rare === 'epic' ? 1.2 : rare === 'rare' ? 1.1 : 1
  const main = Math.round(p * 0.42 * mult)
  const sub = Math.round(p * 0.18 * mult)
  const vit = Math.round(p * 0.12 * mult)
  if (item.slot === 'weapon') {
    return [
      ['Physical / Magical DMG', main],
      ['Direct Hit', sub],
      ['Determination', Math.round(sub * 0.85)],
    ]
  }
  if (item.slot === 'armor') {
    return [
      ['Defense', main],
      ['Vitality', vit + 20],
      ['Tenacity / Mind', sub],
    ]
  }
  if (item.slot === 'accessory') {
    return [
      ['Critical Hit', sub + 12],
      ['Spell Speed', Math.round(sub * 0.9)],
      ['Piety / Skill Speed', Math.round(sub * 0.7)],
    ]
  }
  return [
    ['Vitality', vit + 10],
    ['Strength / Mind', sub],
    ['Skill / Spell Speed', Math.round(sub * 0.75)],
  ]
}

function toggleMenu() {
  if (!characters.value.length) return
  menuOpen.value = !menuOpen.value
}

function onDocumentClick(event) {
  const root = event.target.closest?.('[data-dropdown]')
  if (!root) menuOpen.value = false
}

async function refreshRoster() {
  try {
    const list = await fetchAdventurers()
    adventurers.value = Array.isArray(list) ? list : []
    if (!adventurers.value.length) {
      characterId.value = ''
      dashboard.value = null
      return
    }
    if (!adventurers.value.some((a) => a.id === characterId.value)) {
      characterId.value = adventurers.value[0].id
    }
  } catch {
    
  }
}

async function loadDashboard() {
  if (!characterId.value) {
    dashboard.value = null
    return
  }
  dashLoading.value = true
  dashError.value = null
  try {
    dashboard.value = await fetchDashboard(characterId.value)
  } catch (e) {
    dashboard.value = null
    dashError.value = e.message
  } finally {
    dashLoading.value = false
  }
}

function restartAuto() {
  clearInterval(bffTimer)
  if (!autoBff.value) return
  loadDashboard()
  bffTimer = setInterval(loadDashboard, 4000)
}

watch([autoBff, characterId], restartAuto)
onMounted(async () => {
  await refreshRoster()
  restartAuto()
  rosterTimer = setInterval(refreshRoster, 3000)
  document.addEventListener('click', onDocumentClick)
})
onUnmounted(() => {
  clearInterval(bffTimer)
  clearInterval(rosterTimer)
  document.removeEventListener('click', onDocumentClick)
})
</script>

<template>
  <div class="stack">
    <section class="panel">
      <header class="panel__head">
        <div class="title">
          <FeedIcon class="thumb" name="bolt" :size="40" />
          <div>
            <p class="eyebrow">Telemetry</p>
            <h2>World Pulse</h2>
          </div>
        </div>
      </header>
      <div class="body">
        <p class="copy">
          El simulador emula el game server como un duty finder continuo:
          progresión, mazmorras, raids, coffers y economía.
        </p>
        <div class="jobs">
          <span><FeedIcon name="progression" :size="40" /> Level</span>
          <span><FeedIcon name="dungeons" :size="40" /> Dungeon</span>
          <span><FeedIcon name="raids" :size="40" /> Raid</span>
          <span><FeedIcon name="gear" :size="40" /> Loot</span>
          <span><FeedIcon name="gil" :size="40" /> Gil</span>
          <span><FeedIcon name="pvp" :size="40" /> PvP</span>
        </div>
      </div>
    </section>

    <section class="panel">
      <header class="panel__head">
        <div class="title">
          <FeedIcon class="thumb" name="character" :size="40" />
          <div>
            <p class="eyebrow">BFF</p>
            <h2>Character Sheet</h2>
          </div>
        </div>
        <label class="auto">
          <input v-model="autoBff" type="checkbox" />
          Auto
        </label>
      </header>
      <div class="body">
        <p class="copy">
          Roster vivo desde telemetría + BFF (<code>WebClient</code>) en paralelo.
        </p>

        <div class="row">
          <div class="field" data-dropdown>
            <span class="field__label">Adventurer</span>
            <button
              type="button"
              class="dropdown__trigger"
              :aria-expanded="menuOpen"
              :disabled="!characters.length"
              @click.stop="toggleMenu"
            >
              <span>{{ selectedLabel }}</span>
              <svg class="chevron" :class="{ open: menuOpen }" viewBox="0 0 12 8" aria-hidden="true">
                <path d="M1 1.5 L6 6.5 L11 1.5" fill="none" stroke="currentColor" stroke-width="1.6" />
              </svg>
            </button>
            <ul v-if="menuOpen" class="dropdown__menu" role="listbox">
              <li
                v-for="char in characters"
                :key="char.id"
                role="option"
                :aria-selected="char.id === characterId"
                :class="{ active: char.id === characterId }"
                @click.stop="selectCharacter(char.id)"
              >
                {{ char.label }}
              </li>
            </ul>
          </div>

          <button
            type="button"
            class="primary"
            :disabled="dashLoading || !characterId"
            @click="loadDashboard"
          >
            {{ dashLoading ? 'Loading…' : 'Inspect' }}
          </button>
        </div>

        <p v-if="!characters.length" class="hint soft">
          Aún no hay aventureros en el feed. Deja correr el simulador.
        </p>
        <p v-if="dashError" class="hint">{{ dashError }}</p>

        <div v-if="dashboard" class="sheet" :key="dashboard.character.id">
          <div class="block">
            <h3>Player</h3>
            <div class="identity">
              <FeedIcon name="player" :size="40" />
              <div>
                <p>{{ dashboard.player.name }}</p>
                <span>{{ dashboard.player.realm }}</span>
              </div>
            </div>
          </div>
          <div class="block">
            <h3>Job</h3>
            <div class="identity">
              <FeedIcon :name="jobIcon(dashboard.character.className)" :size="40" />
              <div>
                <p>{{ dashboard.character.className }}</p>
                <span>Lv. {{ dashboard.character.level }}</span>
              </div>
            </div>
          </div>
          <div class="block wide">
            <h3>
              <FeedIcon name="gear" :size="18" />
              Gear
            </h3>
            <ul>
              <li
                v-for="row in gearRows"
                :key="row.key"
                :data-empty="!row.item"
                :data-open="tipSlot === row.key"
                @mouseenter="row.item && (tipSlot = row.key)"
                @mouseleave="tipSlot = null"
                @click.stop="row.item && toggleTip(row.key)"
              >
                <span class="gear-row">
                  <FeedIcon :name="row.icon" :size="22" />
                  <span>
                    <small class="slot-label">{{ row.label }}</small>
                    <strong>{{ row.item?.name || 'Vacío' }}</strong>
                    <em v-if="row.item">{{ row.item.rarity }}</em>
                  </span>
                </span>
                <span class="mono">{{ row.item ? `i${row.item.power}` : '—' }}</span>

                <div v-if="row.item && tipSlot === row.key" class="item-tip" :data-rarity="row.item.rarity">
                  <header>
                    <FeedIcon :name="row.icon" :size="28" />
                    <div>
                      <p class="tip-name">{{ row.item.name }}</p>
                      <p class="tip-slot">{{ row.label }} · {{ row.item.rarity }}</p>
                    </div>
                  </header>
                  <p class="tip-ilvl">Item Level <strong>{{ row.item.power }}</strong></p>
                  <ul class="tip-stats">
                    <li v-for="stat in gearStats(row.item)" :key="stat[0]">
                      <span>{{ stat[0] }}</span>
                      <strong>+{{ stat[1] }}</strong>
                    </li>
                  </ul>
                </div>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.stack {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  min-height: 0;
  overflow: visible;
}

.panel {
  background: linear-gradient(180deg, #171e2a 0%, #10151e 100%);
  border: 1px solid var(--edge);
  box-shadow: inset 0 1px 0 rgba(198, 163, 90, 0.12);
  position: relative;
}

.panel::before,
.panel::after {
  content: '';
  position: absolute;
  width: 11px;
  height: 11px;
  border-color: var(--gilt);
  border-style: solid;
  opacity: 0.85;
}

.panel::before {
  top: 4px;
  left: 4px;
  border-width: 1.5px 0 0 1.5px;
}

.panel::after {
  bottom: 4px;
  right: 4px;
  border-width: 0 1.5px 1.5px 0;
}

.panel__head {
  display: flex;
  justify-content: space-between;
  gap: 0.75rem;
  align-items: center;
  padding: 0.9rem 1rem 0.75rem;
  border-bottom: 1px solid var(--edge);
  background: linear-gradient(180deg, rgba(34, 43, 58, 0.9), rgba(20, 26, 36, 0.35));
}

.title {
  display: flex;
  gap: 0.65rem;
  align-items: center;
}

.thumb {
  width: 2.6rem !important;
  height: 2.6rem !important;
}

.eyebrow {
  margin: 0;
  font-size: 0.62rem;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: var(--gilt);
  font-weight: 600;
}

h2 {
  margin: 0.12rem 0 0;
  font-family: var(--font-display);
  font-size: 1.05rem;
  letter-spacing: 0.05em;
  font-weight: 600;
}

.auto {
  display: inline-flex;
  gap: 0.35rem;
  align-items: center;
  font-size: 0.72rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--muted);
  font-weight: 600;
}

.body {
  padding: 0.9rem 1rem 1.05rem;
}

.copy {
  margin: 0 0 0.8rem;
  color: var(--muted);
  line-height: 1.45;
  font-size: 0.88rem;
}

.copy code {
  color: var(--crystal);
  background: rgba(94, 182, 216, 0.08);
  border: 1px solid rgba(94, 182, 216, 0.2);
  padding: 0.05rem 0.28rem;
  font-size: 0.78em;
}

.jobs {
  display: flex;
  flex-wrap: wrap;
  gap: 0.45rem;
}

.jobs span {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  border: 1px solid var(--edge);
  background: rgba(0, 0, 0, 0.25);
  padding: 0.28rem 0.55rem 0.28rem 0.32rem;
  font-size: 0.78rem;
  font-weight: 600;
  color: var(--text);
  overflow: visible;
  line-height: 1;
}

.jobs :deep(.feed-icon-wrap) {
  width: 2.5rem !important;
  height: 2.5rem !important;
}

.jobs :deep(.feed-icon) {
  transform: scale(1.22);
  transform-origin: center;
}

.row {
  display: flex;
  gap: 0.65rem;
  align-items: end;
  flex-wrap: wrap;
  margin-bottom: 0.8rem;
}

.field {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  min-width: 13rem;
  z-index: 5;
}

.field__label {
  font-size: 0.62rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--muted);
  font-weight: 600;
}

.dropdown__trigger {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
  width: 100%;
  border: 1px solid var(--edge);
  background: linear-gradient(180deg, #1c2432, #121821);
  color: var(--text);
  padding: 0.5rem 0.65rem;
  text-align: left;
  font-size: 0.88rem;
  font-weight: 500;
}

.dropdown__trigger:hover,
.dropdown__trigger[aria-expanded='true'] {
  border-color: rgba(94, 182, 216, 0.55);
  box-shadow: inset 0 0 0 1px rgba(94, 182, 216, 0.12);
}

.chevron {
  width: 0.7rem;
  height: 0.5rem;
  color: var(--gilt);
  transition: transform 0.15s ease;
  flex-shrink: 0;
}

.chevron.open {
  transform: rotate(180deg);
}

.dropdown__menu {
  position: absolute;
  top: calc(100% + 4px);
  left: 0;
  right: 0;
  margin: 0;
  padding: 0.25rem;
  list-style: none;
  background: linear-gradient(180deg, #1b2330, #10151e);
  border: 1px solid var(--gilt-dim);
  box-shadow:
    0 10px 24px rgba(0, 0, 0, 0.45),
    inset 0 1px 0 rgba(198, 163, 90, 0.12);
  z-index: 20;
}

.dropdown__menu li {
  padding: 0.55rem 0.65rem;
  color: var(--text);
  font-size: 0.88rem;
  cursor: pointer;
  border: 1px solid transparent;
}

.dropdown__menu li:hover {
  background: rgba(94, 182, 216, 0.12);
  border-color: rgba(94, 182, 216, 0.25);
  color: var(--crystal);
}

.dropdown__menu li.active {
  background: rgba(198, 163, 90, 0.14);
  border-color: rgba(198, 163, 90, 0.35);
  color: #f0e2bd;
}

.primary {
  border: 1px solid var(--gilt-dim);
  background: linear-gradient(180deg, rgba(198, 163, 90, 0.28), rgba(198, 163, 90, 0.1));
  color: #f0e2bd;
  padding: 0.48rem 0.85rem;
  font-size: 0.75rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  font-weight: 650;
}

.primary:disabled {
  opacity: 0.5;
}

.hint {
  margin: 0 0 0.65rem;
  color: var(--danger);
  font-size: 0.84rem;
}

.hint.soft {
  color: var(--muted);
}

.dropdown__trigger:disabled {
  opacity: 0.55;
  cursor: default;
}

.sheet {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.55rem;
  animation: fade 0.3s ease both;
}

.block {
  border: 1px solid var(--edge);
  background: rgba(0, 0, 0, 0.22);
  padding: 0.7rem;
}

.block.wide {
  grid-column: 1 / -1;
}

.block h3 {
  margin: 0 0 0.3rem;
  font-size: 0.62rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--muted);
  display: inline-flex;
  gap: 0.35rem;
  align-items: center;
}

.identity {
  display: flex;
  align-items: center;
  gap: 0.7rem;
  min-width: 0;
}

.block p {
  margin: 0 0 0.15rem;
  font-family: var(--font-display);
  font-size: 1rem;
  letter-spacing: 0.03em;
  font-weight: 600;
}

.block span,
.mono {
  font-family: var(--font-mono);
  font-size: 0.72rem;
  color: var(--muted);
}

.block ul {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.block li {
  display: flex;
  justify-content: space-between;
  gap: 0.7rem;
  align-items: center;
  border-bottom: 1px solid rgba(58, 69, 88, 0.55);
  padding-bottom: 0.35rem;
  position: relative;
  cursor: default;
}

.block li:not([data-empty='true']) {
  cursor: pointer;
}

.item-tip {
  position: absolute;
  left: 0;
  right: 0;
  bottom: calc(100% + 0.35rem);
  z-index: 8;
  padding: 0.65rem 0.75rem;
  background: linear-gradient(180deg, #1c2433 0%, #121820 100%);
  border: 1px solid var(--gilt-dim);
  box-shadow: 0 10px 28px rgba(0, 0, 0, 0.45), inset 0 1px 0 rgba(198, 163, 90, 0.18);
  pointer-events: none;
}

.item-tip[data-rarity='Legendary'] {
  border-color: rgba(220, 170, 70, 0.75);
}

.item-tip[data-rarity='Epic'] {
  border-color: rgba(170, 120, 220, 0.65);
}

.item-tip[data-rarity='Rare'] {
  border-color: rgba(90, 150, 220, 0.55);
}

.item-tip header {
  display: flex;
  gap: 0.55rem;
  align-items: center;
  margin-bottom: 0.45rem;
}

.tip-name {
  margin: 0;
  font-family: var(--font-display);
  font-size: 0.95rem;
  font-weight: 600;
  color: var(--gilt);
}

.tip-slot {
  margin: 0.1rem 0 0;
  font-family: var(--font-mono);
  font-size: 0.62rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--muted);
}

.tip-ilvl {
  margin: 0 0 0.4rem;
  font-family: var(--font-mono);
  font-size: 0.72rem;
  color: var(--muted);
}

.tip-ilvl strong {
  color: #e8eef8;
  font-weight: 600;
}

.tip-stats {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.tip-stats li {
  border: 0;
  padding: 0;
  display: flex;
  justify-content: space-between;
  gap: 0.8rem;
  font-size: 0.74rem;
  cursor: default;
}

.tip-stats strong {
  font-family: var(--font-mono);
  font-size: 0.72rem;
  color: #9fd0ff;
}

.gear-row {
  display: inline-flex;
  align-items: center;
  gap: 0.55rem;
  min-width: 0;
}

.slot-label {
  display: block;
  font-family: var(--font-mono);
  font-size: 0.58rem;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--muted);
  margin-bottom: 0.1rem;
}

.block li[data-empty='true'] strong {
  color: var(--muted);
  font-weight: 500;
  font-size: 0.82rem;
}

.block li:last-child {
  border-bottom: 0;
  padding-bottom: 0;
}

.block li strong {
  display: block;
  font-size: 0.9rem;
  font-weight: 600;
}

.block li em {
  font-style: normal;
  color: var(--gilt);
  font-family: var(--font-mono);
  font-size: 0.7rem;
}

@keyframes fade {
  from {
    opacity: 0;
    transform: translateY(6px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 720px) {
  .sheet {
    grid-template-columns: 1fr;
  }

  .field {
    min-width: 100%;
  }
}
</style>
