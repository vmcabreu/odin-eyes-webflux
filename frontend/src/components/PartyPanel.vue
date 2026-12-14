<script setup>
import FeedIcon from './FeedIcon.vue'

defineProps({
  operators: { type: Array, default: () => [] },
  channel: { type: String, required: true },
})

function shortId(id) {
  return (id || '').slice(0, 6)
}

function joinedAt(iso) {
  if (!iso) return '—'
  return new Date(iso).toLocaleTimeString('es-ES', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}
</script>

<template>
  <section class="panel">
    <header class="panel__head">
      <div class="title">
        <FeedIcon class="thumb" name="party" :size="36" />
        <div>
          <p class="eyebrow">Party</p>
          <h2>Operators online</h2>
        </div>
      </div>
      <span class="count">{{ operators.length }}</span>
    </header>

    <div class="body">
      <p v-if="channel !== 'websocket'" class="hint">
        La presencia solo viaja por WebSocket. Cambia a WS para ver la party.
      </p>

      <ul v-else-if="operators.length" class="list">
        <li v-for="op in operators" :key="op.sessionId">
          <span class="dot" aria-hidden="true"></span>
          <div>
            <p class="name">{{ op.name }}</p>
            <p class="meta">{{ shortId(op.sessionId) }} · {{ joinedAt(op.joinedAt) }}</p>
          </div>
        </li>
      </ul>

      <p v-else class="empty">Esperando operadores…</p>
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
  max-height: 12rem;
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

.dot {
  width: 0.55rem;
  height: 0.55rem;
  border-radius: 50%;
  background: #6ecf8c;
  box-shadow: 0 0 8px rgba(110, 207, 140, 0.55);
  flex-shrink: 0;
}

.name {
  margin: 0;
  font-size: 0.86rem;
  font-weight: 600;
}

.meta {
  margin: 0.12rem 0 0;
  font-family: var(--font-mono);
  font-size: 0.68rem;
  color: var(--muted);
}

.hint,
.empty {
  margin: 0;
  font-size: 0.78rem;
  color: var(--muted);
}
</style>
