<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { fetchAdventurers } from '../api/backend'
import FeedIcon from './FeedIcon.vue'

const adventurers = ref([])
let timer

const JOB_ICONS = {
  'White Mage': 'job-whm',
  Scholar: 'job-sch',
  Dragoon: 'job-drg',
  Ranger: 'job-rng',
  Guardian: 'job-gdn',
  Ninja: 'job-nin',
}

const duties = computed(() =>
  adventurers.value
    .filter((a) => a.duty)
    .sort((a, b) => {
      const order = { in_progress: 0, wiped: 1, cleared: 2 }
      return (order[a.duty.phase] ?? 9) - (order[b.duty.phase] ?? 9)
    }),
)

function jobIcon(className) {
  return JOB_ICONS[className] || 'job-adv'
}

function phaseLabel(phase) {
  if (phase === 'in_progress') return 'In progress'
  if (phase === 'cleared') return 'Cleared'
  if (phase === 'wiped') return 'Wiped'
  return phase || '—'
}

function dutyIcon(duty) {
  if (!duty) return 'dungeons'
  if (duty.phase === 'wiped') return 'wipe'
  if (duty.kind === 'raid') return 'raids'
  if (duty.phase === 'cleared') return 'dungeon-clear'
  return 'dungeons'
}

async function refreshDuties() {
  try {
    const list = await fetchAdventurers()
    adventurers.value = Array.isArray(list) ? list : []
  } catch {
    
  }
}

onMounted(() => {
  refreshDuties()
  timer = setInterval(refreshDuties, 3000)
})

onUnmounted(() => clearInterval(timer))
</script>

<template>
  <section class="panel">
    <header class="panel__head">
      <div class="title">
        <FeedIcon class="thumb" name="dungeons" :size="36" />
        <div>
          <p class="eyebrow">Instance</p>
          <h2>Duties en vivo</h2>
        </div>
      </div>
      <span class="count">{{ duties.length }}</span>
    </header>

    <div class="body">
      <ul v-if="duties.length" class="list">
        <li v-for="adv in duties" :key="adv.id" :data-phase="adv.duty.phase">
          <FeedIcon :name="dutyIcon(adv.duty)" :size="22" />
          <div class="grow">
            <p class="name">
              <FeedIcon :name="jobIcon(adv.className)" :size="16" />
              {{ adv.name }}
            </p>
            <p class="meta">
              {{ adv.duty.kind === 'raid' ? 'Raid' : 'Dungeon' }} · {{ adv.duty.name }}
            </p>
          </div>
          <span class="phase">{{ phaseLabel(adv.duty.phase) }}</span>
        </li>
      </ul>
      <p v-else class="empty">Nadie en mazmorra/raid todavía.</p>
    </div>
  </section>
</template>

<style scoped>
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
  padding: 0.85rem 1rem 0.7rem;
  border-bottom: 1px solid var(--edge);
  background: linear-gradient(180deg, rgba(34, 43, 58, 0.9), rgba(20, 26, 36, 0.35));
}

.title {
  display: flex;
  gap: 0.65rem;
  align-items: center;
}

.thumb {
  width: 2.5rem !important;
  height: 2.5rem !important;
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
  font-size: 1rem;
  letter-spacing: 0.04em;
  font-weight: 600;
}

.count {
  font-family: var(--font-mono);
  font-size: 0.85rem;
  color: var(--gilt);
  border: 1px solid var(--gilt-dim);
  padding: 0.2rem 0.45rem;
}

.body {
  padding: 0.75rem 0.9rem 0.9rem;
  max-height: 14rem;
  overflow: auto;
}

.list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.list li {
  display: flex;
  gap: 0.55rem;
  align-items: center;
  padding: 0.4rem 0.45rem;
  border: 1px solid rgba(58, 69, 88, 0.55);
  background: rgba(0, 0, 0, 0.18);
}

.list li[data-phase='in_progress'] {
  border-color: rgba(110, 168, 220, 0.45);
}

.list li[data-phase='cleared'] {
  border-color: rgba(120, 180, 120, 0.4);
}

.list li[data-phase='wiped'] {
  border-color: rgba(200, 90, 90, 0.5);
}

.grow {
  min-width: 0;
  flex: 1;
}

.name {
  margin: 0;
  font-size: 0.86rem;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
}

.meta {
  margin: 0.12rem 0 0;
  font-family: var(--font-mono);
  font-size: 0.68rem;
  color: var(--muted);
}

.phase {
  font-family: var(--font-mono);
  font-size: 0.62rem;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  color: var(--gilt);
  flex-shrink: 0;
}

.empty {
  margin: 0;
  font-size: 0.78rem;
  color: var(--muted);
}
</style>
