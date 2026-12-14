<script setup>
import { computed, ref, watch } from 'vue'
import { acknowledgeAlert, resolveAlert } from '../api/backend'
import FeedIcon from './FeedIcon.vue'

const DENSITY_KEY = 'realmops.feedDensity'

const props = defineProps({
  alerts: { type: Array, required: true },
  connected: { type: Boolean, required: true },
  error: { type: String, default: null },
  channel: { type: String, required: true },
  operator: { type: String, required: true },
  selectedId: { type: String, default: null },
})

defineEmits(['clear', 'channel-change', 'select'])

const statusFilter = ref('OPEN')
const systemFilter = ref('ALL')
const busyId = ref(null)
const actionError = ref(null)
const density = ref(localStorage.getItem(DENSITY_KEY) === 'compact' ? 'compact' : 'journal')

watch(density, (v) => localStorage.setItem(DENSITY_KEY, v))

function setDensity(mode) {
  density.value = mode
}

const systems = [
  ['ALL', 'All systems', 'all'],
  ['progression', 'Progression', 'progression'],
  ['dungeons', 'Dungeons', 'dungeons'],
  ['raids', 'Raids', 'raids'],
  ['loot', 'Loot', 'loot'],
  ['economy', 'Economy', 'gil'],
  ['pvp', 'PvP', 'pvp'],
  ['quests', 'Quests', 'quests'],
  ['social', 'Social', 'social'],
  ['crafting', 'Crafting', 'crafting'],
]

const statusFilters = [
  ['OPEN', 'Open', 'open'],
  ['CRIT', 'Critical', 'critical'],
  ['ACK', 'Ack', 'ack'],
  ['ALL', 'All', 'journal'],
]

const filtered = computed(() => {
  let list = props.alerts

  if (systemFilter.value !== 'ALL') {
    list = list.filter((a) => a.service === systemFilter.value)
  }

  if (statusFilter.value === 'OPEN') list = list.filter((a) => a.status === 'OPEN')
  else if (statusFilter.value === 'ACK') list = list.filter((a) => a.status === 'ACKNOWLEDGED')
  else if (statusFilter.value === 'CRIT') {
    list = list.filter(
      (a) => a.status === 'OPEN' && (a.severity === 'CRITICAL' || a.severity === 'HIGH'),
    )
  }

  return list
})

const serviceFallback = {
  progression: 'progression',
  dungeons: 'dungeons',
  raids: 'raids',
  loot: 'loot',
  economy: 'gil',
  pvp: 'pvp',
  quests: 'quests',
  social: 'social',
  crafting: 'crafting',
}

function feedIcon(alert) {
  const msg = (alert?.message || '')
    .toLowerCase()
    .normalize('NFD')
    .replace(/\p{M}/gu, '')
  const service = alert?.service || ''

  
  if (service === 'economy') return 'gil'

  if (msg.includes('wipe')) return 'wipe'
  if (msg.includes('nivel maximo')) return 'maxlevel'
  if (msg.includes('ha subido al nivel') || msg.includes('nivel ')) return 'levelup'
  if (msg.includes('ha conseguido') || msg.includes('equipo de progresion') || msg.includes('progresion de equipo') || msg.includes('equipo obtenido')) return 'gear'
  if (msg.includes('entrando en raid')) return 'raids'
  if (msg.includes('entrando en mazmorra')) return 'dungeons'
  if (msg.includes('drop legendario') || msg.includes('filo del')) return 'drop'
  if (msg.includes('jefe derrotado') || msg.includes('archilich')) return 'boss'
  if (msg.includes('mazmorra completada')) return 'dungeon-clear'
  if (msg.includes('logro')) return 'achievement'
  if (msg.includes('gremio')) return 'guild'
  if (msg.includes('pvp') || msg.includes('arena') || msg.includes('victorias')) return 'arena'
  if (msg.includes('craft')) return 'craft'
  if (msg.includes('gil') || msg.includes('mercado') || msg.includes('econom')) return 'gil'
  if (msg.includes('anomal') || msg.includes('inflacion')) return 'anomaly'
  if (msg.includes('mision')) return 'quests'

  return serviceFallback[service] || 'signal'
}

function tone(severity) {
  const s = (severity || '').toUpperCase()
  if (s === 'CRITICAL' || s === 'HIGH') return 'danger'
  if (s === 'MEDIUM') return 'warn'
  return 'info'
}

function formatTime(iso) {
  if (!iso) return '—'
  return new Date(iso).toLocaleTimeString('es-ES', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

async function ack(alert) {
  busyId.value = alert.id
  actionError.value = null
  try {
    await acknowledgeAlert(alert.id, props.operator)
  } catch (e) {
    actionError.value = e.message
  } finally {
    busyId.value = null
  }
}

async function resolve(alert) {
  busyId.value = alert.id
  actionError.value = null
  try {
    await resolveAlert(alert.id, props.operator)
  } catch (e) {
    actionError.value = e.message
  } finally {
    busyId.value = null
  }
}
</script>

<template>
  <section class="panel" :data-density="density">
    <header class="panel__head">
      <div class="head-title">
        <FeedIcon class="head-seal" name="journal" :size="36" />
        <div>
          <p class="eyebrow">Journal</p>
          <h2>Duty Feed</h2>
        </div>
      </div>
      <div class="head-actions">
        <div class="tabs density">
          <button type="button" :class="{ active: density === 'journal' }" @click="setDensity('journal')">
            Journal
          </button>
          <button type="button" :class="{ active: density === 'compact' }" @click="setDensity('compact')">
            Compact
          </button>
        </div>
        <div class="tabs">
          <button
            type="button"
            :class="{ active: channel === 'websocket' }"
            @click="$emit('channel-change', 'websocket')"
          >
            WS
          </button>
          <button
            type="button"
            :class="{ active: channel === 'sse' }"
            @click="$emit('channel-change', 'sse')"
          >
            SSE
          </button>
        </div>
        <span class="link" :data-on="connected">
          <FeedIcon name="signal" :size="16" />
          {{ connected ? 'LINKED' : 'OFFLINE' }}
        </span>
      </div>
    </header>

    <div class="filters">
      <button
        v-for="opt in statusFilters"
        :key="opt[0]"
        type="button"
        :class="{ active: statusFilter === opt[0] }"
        @click="statusFilter = opt[0]"
      >
        <FeedIcon :name="opt[2]" :size="opt[2] === 'ack' ? 26 : 20" />
        {{ opt[1] }}
      </button>
      <button type="button" class="ghost" @click="$emit('clear')">Clear</button>
    </div>

    <div class="systems">
      <button
        v-for="opt in systems"
        :key="opt[0]"
        type="button"
        class="sys"
        :class="{ active: systemFilter === opt[0] }"
        :title="opt[1]"
        @click="systemFilter = opt[0]"
      >
        <FeedIcon :name="opt[2]" :size="24" />
        <span>{{ opt[1] }}</span>
      </button>
    </div>

    <p v-if="error || actionError" class="banner">{{ error || actionError }}</p>

    <div class="feed">
      <article
        v-for="alert in filtered"
        :key="alert.id"
        class="duty"
        :data-tone="tone(alert.severity)"
        :data-status="alert.status"
        :data-selected="selectedId === alert.id"
        @click="$emit('select', alert.id)"
      >
        <div class="duty__icon" :data-tone="tone(alert.severity)" :data-icon="feedIcon(alert)">
          <FeedIcon :name="feedIcon(alert)" :size="40" />
        </div>

        <div class="duty__main">
          <div class="duty__top">
            <div class="tags">
              <span class="sev">{{ alert.severity }}</span>
              <span class="svc">{{ alert.service }}</span>
              <span class="st">{{ alert.status }}</span>
            </div>
            <time>{{ formatTime(alert.updatedAt || alert.createdAt) }}</time>
          </div>
          <p class="duty__msg">{{ alert.message }}</p>
          <div class="duty__meta">
            <span>{{ alert.source }} · {{ alert.region }}</span>
            <span v-if="alert.acknowledgedBy">ack {{ alert.acknowledgedBy }}</span>
          </div>
          <div class="duty__actions" @click.stop>
            <button
              type="button"
              :disabled="busyId === alert.id || alert.status !== 'OPEN'"
              @click="ack(alert)"
            >
              Acknowledge
            </button>
            <button
              type="button"
              class="resolve"
              :disabled="busyId === alert.id || alert.status === 'RESOLVED'"
              @click="resolve(alert)"
            >
              Resolve
            </button>
          </div>
        </div>
      </article>

      <p v-if="!filtered.length" class="empty">No duties in this filter.</p>
    </div>
  </section>
</template>

<style scoped>
.panel {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  max-height: 100%;
  overflow: hidden;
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
  z-index: 2;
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
  gap: 1rem;
  padding: 0.95rem 1rem 0.8rem;
  border-bottom: 1px solid var(--edge);
  background: linear-gradient(180deg, rgba(34, 43, 58, 0.9), rgba(20, 26, 36, 0.4));
  flex-shrink: 0;
}

.head-title {
  display: flex;
  gap: 0.65rem;
  align-items: center;
}

.head-seal {
  width: 2.4rem !important;
  height: 2.4rem !important;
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
  margin: 0.15rem 0 0;
  font-family: var(--font-display);
  font-size: 1.2rem;
  letter-spacing: 0.06em;
  font-weight: 600;
}

.head-actions {
  display: flex;
  gap: 0.55rem;
  align-items: center;
  flex-wrap: wrap;
}

.tabs {
  display: inline-flex;
  border: 1px solid var(--edge);
  background: rgba(0, 0, 0, 0.25);
}

.tabs button,
.filters button {
  border: 0;
  background: transparent;
  color: var(--muted);
  padding: 0.35rem 0.65rem;
  font-size: 0.72rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 0.28rem;
  overflow: visible;
}

.tabs button.active,
.filters button.active {
  background: linear-gradient(180deg, rgba(94, 182, 216, 0.22), rgba(94, 182, 216, 0.08));
  color: var(--crystal);
  border-bottom: 1px solid var(--crystal);
}

.link {
  display: inline-flex;
  gap: 0.35rem;
  align-items: center;
  font-family: var(--font-mono);
  font-size: 0.72rem;
  color: var(--muted);
}

.link[data-on='true'] {
  color: var(--ok);
}

.filters,
.systems {
  display: flex;
  gap: 0.25rem;
  flex-wrap: wrap;
  padding: 0.55rem 0.9rem 0;
  align-items: center;
  flex-shrink: 0;
}

.systems {
  padding-top: 0.4rem;
  padding-bottom: 0.15rem;
}

.sys {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  border: 1px solid var(--edge);
  background: rgba(0, 0, 0, 0.22);
  color: var(--muted);
  padding: 0.32rem 0.55rem;
  font-size: 0.7rem;
  font-weight: 600;
  overflow: visible;
}

.sys.active {
  color: var(--gilt);
  border-color: var(--gilt-dim);
  background: rgba(198, 163, 90, 0.12);
}

.ghost {
  margin-left: auto;
  border: 1px solid var(--edge) !important;
  color: var(--text) !important;
}

.banner {
  margin: 0.65rem 0.9rem 0;
  padding: 0.55rem 0.7rem;
  border: 1px solid rgba(208, 101, 95, 0.45);
  background: rgba(208, 101, 95, 0.1);
  color: #efb0ab;
  font-size: 0.84rem;
}

.feed {
  padding: 0.75rem 0.9rem 1rem;
  flex: 1 1 auto;
  min-height: 0;
  overflow-x: hidden;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  overscroll-behavior: contain;
}

.duty {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 0.75rem;
  padding: 0.7rem 0.75rem;
  background: rgba(0, 0, 0, 0.22);
  border: 1px solid var(--edge);
  border-left: 3px solid var(--crystal-dim);
  animation: in 0.25s ease both;
  cursor: pointer;
}

.duty:hover {
  border-color: rgba(94, 182, 216, 0.4);
}

.duty[data-selected='true'] {
  border-color: var(--gilt-dim);
  background: rgba(198, 163, 90, 0.08);
}

.duty[data-tone='danger'] {
  border-left-color: var(--danger);
}

.duty[data-tone='warn'] {
  border-left-color: var(--warn);
}

.duty[data-tone='info'] {
  border-left-color: var(--crystal);
}

.duty[data-status='RESOLVED'] {
  opacity: 0.5;
}

.duty__icon {
  width: 3rem;
  height: 3rem;
  display: grid;
  place-items: center;
  padding: 0.15rem;
  overflow: visible;
  background: rgba(0, 0, 0, 0.35);
  border: 1px solid rgba(198, 163, 90, 0.28);
  border-radius: 4px;
}

.duty__icon :deep(.feed-icon-wrap) {
  width: 2.55rem !important;
  height: 2.55rem !important;
}

.duty__icon :deep(.feed-icon) {
  filter: drop-shadow(0 1px 4px rgba(0, 0, 0, 0.55));
}

.duty__top {
  display: flex;
  justify-content: space-between;
  gap: 0.6rem;
  margin-bottom: 0.25rem;
}

.tags {
  display: flex;
  gap: 0.3rem;
  flex-wrap: wrap;
}

.tags span {
  font-family: var(--font-mono);
  font-size: 0.64rem;
  letter-spacing: 0.04em;
  border: 1px solid var(--edge);
  padding: 0.12rem 0.38rem;
  background: rgba(0, 0, 0, 0.25);
}

.sev {
  color: var(--danger);
}
.svc {
  color: var(--crystal);
}
.st {
  color: var(--gilt);
}

time,
.duty__meta {
  font-family: var(--font-mono);
  font-size: 0.7rem;
  color: var(--muted);
}

.duty__msg {
  margin: 0 0 0.35rem;
  font-size: 0.92rem;
  font-weight: 600;
  letter-spacing: 0.01em;
  line-height: 1.35;
}

.duty__meta {
  display: flex;
  justify-content: space-between;
  gap: 0.6rem;
  margin-bottom: 0.5rem;
}

.duty__actions {
  display: flex;
  gap: 0.35rem;
}

.duty__actions button {
  border: 1px solid var(--edge);
  background: rgba(94, 182, 216, 0.08);
  color: var(--crystal);
  padding: 0.32rem 0.6rem;
  font-size: 0.72rem;
  letter-spacing: 0.05em;
  text-transform: uppercase;
  font-weight: 600;
}

.duty__actions button.resolve {
  background: rgba(198, 163, 90, 0.08);
  color: var(--gilt);
  border-color: var(--gilt-dim);
}

.duty__actions button:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

.duty__actions button:not(:disabled):hover {
  border-color: currentColor;
}

.empty {
  margin: 2rem auto;
  color: var(--muted);
  font-family: var(--font-display);
  letter-spacing: 0.08em;
  text-transform: uppercase;
  font-size: 0.85rem;
}

@keyframes in {
  from {
    opacity: 0;
    transform: translateX(-6px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.panel[data-density='compact'] .feed {
  gap: 0.28rem;
  padding: 0.5rem 0.65rem 0.75rem;
}

.panel[data-density='compact'] .duty {
  gap: 0.45rem;
  padding: 0.4rem 0.5rem;
}

.panel[data-density='compact'] .duty__icon {
  width: 2.15rem;
  height: 2.15rem;
  padding: 0.08rem;
}

.panel[data-density='compact'] .duty__icon :deep(.feed-icon-wrap) {
  width: 1.85rem !important;
  height: 1.85rem !important;
}

.panel[data-density='compact'] .duty__msg {
  font-size: 0.82rem;
  line-height: 1.25;
  margin: 0.1rem 0;
}

.panel[data-density='compact'] .duty__meta,
.panel[data-density='compact'] .tags {
  font-size: 0.62rem;
}

.panel[data-density='compact'] .duty__actions button {
  padding: 0.22rem 0.45rem;
  font-size: 0.62rem;
}

.panel[data-density='compact'] .systems {
  gap: 0.3rem;
  padding: 0.4rem 0.65rem;
}

.panel[data-density='compact'] .sys {
  padding: 0.3rem 0.4rem;
  font-size: 0.62rem;
}

.panel[data-density='compact'] .filters {
  padding: 0.4rem 0.65rem;
  gap: 0.3rem;
}
</style>
