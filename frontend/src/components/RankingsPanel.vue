<script setup>
import { onMounted, onUnmounted, ref, watch } from 'vue'
import { fetchRankings } from '../api/backend'
import FeedIcon from './FeedIcon.vue'

const props = defineProps({
  refreshKey: { type: Number, default: 0 },
})

const rankings = ref(null)
const error = ref(null)
let timer

async function load() {
  try {
    rankings.value = await fetchRankings()
    error.value = null
  } catch (e) {
    error.value = e.message
  }
}

watch(() => props.refreshKey, load)
onMounted(() => {
  load()
  timer = setInterval(load, 4000)
})
onUnmounted(() => clearInterval(timer))
</script>

<template>
  <section class="panel">
    <header class="panel__head">
      <div class="title">
        <FeedIcon class="thumb" name="rankings" :size="36" />
        <div>
          <p class="eyebrow">Leaderboard</p>
          <h2>Live rankings</h2>
        </div>
      </div>
    </header>

    <div class="body">
      <p v-if="error" class="hint">{{ error }}</p>

      <div v-if="rankings" class="grid">
        <div class="block">
          <h3>By system</h3>
          <ol>
            <li v-for="row in rankings.bySystem" :key="row.name">
              <span>{{ row.name }}</span>
              <strong>{{ row.count }}</strong>
            </li>
          </ol>
        </div>
        <div class="block">
          <h3>By adventurer</h3>
          <ol>
            <li v-for="row in rankings.byPlayer" :key="row.name">
              <span>{{ row.name }}</span>
              <strong>{{ row.count }}</strong>
            </li>
          </ol>
          <p v-if="!rankings.byPlayer?.length" class="empty">Sin datos aún</p>
        </div>
        <div class="footer">
          <span>Critical/High <b>{{ rankings.criticalOrHigh }}</b></span>
          <span>Total <b>{{ rankings.totalEvents }}</b></span>
        </div>
      </div>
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
  letter-spacing: 0.05em;
  font-weight: 600;
}

.body {
  padding: 0.75rem 0.9rem 0.9rem;
}

.grid {
  display: flex;
  flex-direction: column;
  gap: 0.55rem;
}

.block {
  border: 1px solid var(--edge);
  background: rgba(0, 0, 0, 0.22);
  padding: 0.6rem 0.65rem;
}

.block h3 {
  margin: 0 0 0.4rem;
  font-size: 0.62rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--muted);
}

ol {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

li {
  display: flex;
  justify-content: space-between;
  gap: 0.6rem;
  font-size: 0.84rem;
}

li span {
  color: var(--text);
}

li strong {
  font-family: var(--font-mono);
  color: var(--crystal);
  font-weight: 600;
}

.footer {
  display: flex;
  justify-content: space-between;
  gap: 0.6rem;
  font-size: 0.75rem;
  color: var(--muted);
  font-family: var(--font-mono);
}

.footer b {
  color: var(--gilt);
  font-weight: 650;
}

.hint,
.empty {
  margin: 0;
  color: var(--muted);
  font-size: 0.8rem;
}
</style>
