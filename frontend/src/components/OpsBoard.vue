<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import EventDetailDrawer from './EventDetailDrawer.vue'
import LiveAlertsPanel from './LiveAlertsPanel.vue'
import OpsControlPanel from './OpsControlPanel.vue'
import PartyPanel from './PartyPanel.vue'
import DutyLivePanel from './DutyLivePanel.vue'
import OperatorHistoryPanel from './OperatorHistoryPanel.vue'
import RankingsPanel from './RankingsPanel.vue'
import FeedIcon from './FeedIcon.vue'
import StatsBar from './StatsBar.vue'
import { fetchSimulatorStatus, fetchStats, startSimulator, stopSimulator } from '../api/backend'
import { useAlertChannel } from '../composables/useAlertChannel'
import { useAuth } from '../composables/useAuth'
import { useOperator } from '../composables/useOperator'

const emit = defineEmits(['logout'])

const { session, logout } = useAuth()
const { operator } = useOperator()
const { alerts, connected, error, channel, operators, clearAlerts, setChannel } =
  useAlertChannel('websocket', operator)

const rankingsTick = ref(0)
const stats = ref(null)
const sim = ref({ running: false, emitted: 0 })
const simBusy = ref(false)
const selectedId = ref(null)
const drawerBusy = ref(false)
const leaving = ref(false)
const historyOpen = ref(false)
let statsTimer
let simTimer

const selectedAlert = computed(
  () => alerts.value.find((a) => a.id === selectedId.value) ?? null,
)

function openAlert(id) {
  selectedId.value = id
}

function closeDrawer() {
  selectedId.value = null
}

async function refreshStats() {
  try {
    stats.value = await fetchStats()
  } catch {
    
  }
}

async function refreshSim() {
  try {
    sim.value = await fetchSimulatorStatus()
  } catch {
    
  }
}

async function toggleSimulator() {
  simBusy.value = true
  try {
    sim.value = sim.value.running ? await stopSimulator() : await startSimulator()
  } finally {
    simBusy.value = false
  }
}

async function onLogout() {
  leaving.value = true
  try {
    await logout()
    emit('logout')
  } finally {
    leaving.value = false
  }
}

watch(alerts, () => {
  refreshStats()
  rankingsTick.value += 1
  if (selectedId.value && !alerts.value.some((a) => a.id === selectedId.value)) {
    selectedId.value = null
  }
}, { deep: true })

onMounted(async () => {
  await Promise.all([refreshStats(), refreshSim()])
  if (!sim.value.running) {
    sim.value = await startSimulator()
  }
  statsTimer = setInterval(refreshStats, 3000)
  simTimer = setInterval(refreshSim, 2500)
})

onUnmounted(() => {
  clearInterval(statsTimer)
  clearInterval(simTimer)
})
</script>

<template>
  <div class="shell">
    <header class="top">
      <div class="brand">
        <FeedIcon class="seal" name="logo" :size="76" />
        <div>
          <p class="kicker">Duty · Live Operations</p>
          <h1>Odin's Eye</h1>
        </div>
      </div>

      <div class="top__side">
        <div class="meter" :data-on="sim.running">
          <FeedIcon :name="sim.running ? 'bolt' : 'signal'" :size="22" />
          <div>
            <p class="meter__label">Server telemetry</p>
            <p class="meter__value">
              {{ sim.running ? 'SYNCHRONIZED' : 'HALTED' }}
              <span>{{ sim.emitted }}</span>
            </p>
          </div>
          <button type="button" class="btn-gilt" :disabled="simBusy" @click="toggleSimulator">
            {{ sim.running ? 'Pause' : 'Resume' }}
          </button>
        </div>

        <div class="operator">
          <FeedIcon name="operator" :size="22" />
          <div>
            <p class="operator__name">{{ session?.displayName || operator }}</p>
            <p class="operator__role">{{ session?.role || 'Operator' }} · {{ operator }}</p>
          </div>
          <button
            type="button"
            class="btn-history"
            title="Operator history"
            aria-label="Operator history"
            @click="historyOpen = true"
          >
            <FeedIcon name="journal" :size="18" />
          </button>
          <button type="button" class="btn-leave" :disabled="leaving" @click="onLogout">
            {{ leaving ? '…' : 'Leave' }}
          </button>
        </div>
      </div>
    </header>

    <StatsBar :stats="stats" />

    <main class="layout">
      <LiveAlertsPanel
        class="col-alerts"
        :alerts="alerts"
        :connected="connected"
        :error="error"
        :channel="channel"
        :operator="operator"
        :selected-id="selectedId"
        @clear="clearAlerts"
        @channel-change="setChannel"
        @select="openAlert"
      />
      <div class="col-ops">
        <DutyLivePanel class="ops-card" />
        <PartyPanel class="ops-card" :operators="operators" :channel="channel" />
        <RankingsPanel class="ops-card" :refresh-key="rankingsTick" />
        <OpsControlPanel class="ops-main" />
      </div>
    </main>

    <OperatorHistoryPanel
      :open="historyOpen"
      :operator="operator"
      :refresh-key="rankingsTick"
      @close="historyOpen = false"
    />

    <EventDetailDrawer
      :alert="selectedAlert"
      :operator="operator"
      :busy="drawerBusy"
      @close="closeDrawer"
      @busy="drawerBusy = $event"
    />
  </div>
</template>

<style scoped>
.shell {
  width: min(1260px, calc(100% - 1.5rem));
  margin: 0 auto;
  padding: 1rem 0 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
}

.top {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  align-items: center;
  padding: 0.85rem 1rem;
  background: linear-gradient(180deg, #1b2330 0%, #121821 100%);
  border: 1px solid var(--edge);
  box-shadow: inset 0 1px 0 rgba(198, 163, 90, 0.18);
  position: relative;
}

.top::before,
.top::after {
  content: '';
  position: absolute;
  width: 12px;
  height: 12px;
  border-color: var(--gilt);
  border-style: solid;
  opacity: 0.9;
}

.top::before {
  top: 4px;
  left: 4px;
  border-width: 1.5px 0 0 1.5px;
}

.top::after {
  bottom: 4px;
  right: 4px;
  border-width: 0 1.5px 1.5px 0;
}

.brand {
  display: flex;
  gap: 0.85rem;
  align-items: center;
}

.seal {
  width: 4.75rem !important;
  height: 4.75rem !important;
  filter: drop-shadow(0 0 14px rgba(198, 163, 90, 0.4));
}

.seal :deep(.feed-icon) {
  transform: scale(1.12);
}

.kicker {
  margin: 0;
  font-size: 0.68rem;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: var(--gilt);
  font-weight: 600;
}

h1 {
  margin: 0.1rem 0 0;
  font-family: var(--font-display);
  font-size: clamp(1.55rem, 2.8vw, 2.05rem);
  letter-spacing: 0.04em;
  font-weight: 600;
  color: var(--text);
}

.top__side {
  display: flex;
  gap: 0.65rem;
  align-items: center;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.meter {
  display: flex;
  gap: 0.65rem;
  align-items: center;
  padding: 0.45rem 0.55rem 0.45rem 0.65rem;
  background: rgba(0, 0, 0, 0.28);
  border: 1px solid var(--edge);
  color: var(--crystal);
  min-width: 16rem;
}

.meter[data-on='true'] {
  border-color: rgba(94, 182, 216, 0.45);
}

.meter__label {
  margin: 0;
  font-size: 0.62rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--muted);
  font-weight: 600;
}

.meter__value {
  margin: 0.08rem 0 0;
  font-family: var(--font-mono);
  font-size: 0.82rem;
  color: var(--text);
  display: flex;
  gap: 0.45rem;
  align-items: baseline;
}

.meter__value span {
  color: var(--gilt);
}

.btn-gilt {
  margin-left: auto;
  border: 1px solid var(--gilt-dim);
  background: linear-gradient(180deg, rgba(198, 163, 90, 0.22), rgba(198, 163, 90, 0.08));
  color: #f0e2bd;
  padding: 0.4rem 0.7rem;
  font-size: 0.75rem;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  font-weight: 600;
}

.btn-gilt:hover:not(:disabled) {
  border-color: var(--gilt);
  background: linear-gradient(180deg, rgba(198, 163, 90, 0.32), rgba(198, 163, 90, 0.12));
}

.operator {
  display: flex;
  gap: 0.55rem;
  align-items: center;
  padding: 0.4rem 0.5rem 0.4rem 0.6rem;
  background: rgba(0, 0, 0, 0.28);
  border: 1px solid var(--edge);
  color: var(--gilt);
  min-width: 12rem;
}

.operator__name {
  margin: 0;
  font-family: var(--font-mono);
  font-size: 0.84rem;
  color: var(--text);
}

.operator__role {
  margin: 0.08rem 0 0;
  font-size: 0.68rem;
  color: var(--muted);
}

.btn-leave {
  margin-left: auto;
  border: 1px solid var(--edge);
  background: rgba(208, 101, 95, 0.12);
  color: #e7b0ac;
  padding: 0.35rem 0.55rem;
  font-size: 0.7rem;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  font-weight: 650;
}

.btn-leave:hover:not(:disabled) {
  border-color: rgba(208, 101, 95, 0.55);
}

.layout {
  display: grid;
  grid-template-columns: 1.28fr 0.82fr;
  gap: 0.85rem;
  align-items: start;
}

.col-alerts {
  height: min(78vh, 820px);
  min-height: 28rem;
  overflow: hidden;
  position: sticky;
  top: 0.75rem;
}

.col-ops {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  min-height: 0;
  overflow: visible;
}

.ops-card,
.ops-main {
  flex: 0 0 auto;
  max-height: none;
  overflow: visible;
}

.btn-history {
  border: 1px solid var(--gilt-dim);
  background: rgba(198, 163, 90, 0.08);
  color: var(--gilt);
  width: 2.15rem;
  height: 2.15rem;
  display: grid;
  place-items: center;
  padding: 0;
  flex-shrink: 0;
}

.btn-history:hover {
  border-color: var(--gilt);
  background: rgba(198, 163, 90, 0.16);
}

@media (max-width: 980px) {
  .top {
    flex-direction: column;
    align-items: stretch;
  }

  .layout {
    grid-template-columns: 1fr;
  }

  .col-alerts {
    position: static;
    height: min(70vh, 640px);
    min-height: 22rem;
  }

  .meter {
    min-width: 0;
    width: 100%;
  }
}
</style>
