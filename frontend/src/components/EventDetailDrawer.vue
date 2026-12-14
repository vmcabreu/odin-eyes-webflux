<script setup>
import { computed } from 'vue'
import { acknowledgeAlert, resolveAlert } from '../api/backend'
import RealmIcon from './RealmIcon.vue'

const props = defineProps({
  alert: { type: Object, default: null },
  operator: { type: String, required: true },
  busy: { type: Boolean, default: false },
})

const emit = defineEmits(['close', 'busy'])

const open = computed(() => !!props.alert)

const known = new Set([
  'progression',
  'dungeons',
  'raids',
  'loot',
  'economy',
  'pvp',
  'quests',
  'social',
  'crafting',
])

function iconFor(service) {
  return known.has(service) ? service : 'signal'
}

function formatFull(iso) {
  if (!iso) return '—'
  return new Date(iso).toLocaleString('es-ES')
}

async function ack() {
  emit('busy', true)
  try {
    await acknowledgeAlert(props.alert.id, props.operator)
  } finally {
    emit('busy', false)
  }
}

async function resolve() {
  emit('busy', true)
  try {
    await resolveAlert(props.alert.id, props.operator)
  } finally {
    emit('busy', false)
  }
}

</script>

<template>
  <Teleport to="body">
    <div v-if="open" class="overlay" @click.self="$emit('close')">
      <aside class="drawer" role="dialog" aria-modal="true" :aria-label="alert.message">
        <header class="drawer__head">
          <div class="title">
            <span class="hex"><RealmIcon :name="iconFor(alert.service)" :size="20" /></span>
            <div>
              <p class="eyebrow">Event detail</p>
              <h2>{{ alert.service }}</h2>
            </div>
          </div>
          <button type="button" class="x" @click="$emit('close')">Close</button>
        </header>

        <div class="drawer__body">
          <p class="msg">{{ alert.message }}</p>

          <dl class="grid">
            <div>
              <dt>Severity</dt>
              <dd :data-sev="alert.severity">{{ alert.severity }}</dd>
            </div>
            <div>
              <dt>Status</dt>
              <dd>{{ alert.status }}</dd>
            </div>
            <div>
              <dt>Source</dt>
              <dd>{{ alert.source }}</dd>
            </div>
            <div>
              <dt>Region</dt>
              <dd>{{ alert.region }}</dd>
            </div>
            <div>
              <dt>Created</dt>
              <dd>{{ formatFull(alert.createdAt) }}</dd>
            </div>
            <div>
              <dt>Updated</dt>
              <dd>{{ formatFull(alert.updatedAt) }}</dd>
            </div>
            <div class="wide">
              <dt>Event ID</dt>
              <dd class="mono">{{ alert.id }}</dd>
            </div>
            <div v-if="alert.acknowledgedBy" class="wide">
              <dt>Acknowledged by</dt>
              <dd>{{ alert.acknowledgedBy }}</dd>
            </div>
          </dl>
        </div>

        <footer class="drawer__foot">
          <button
            type="button"
            class="btn crystal"
            :disabled="busy || alert.status !== 'OPEN'"
            @click="ack"
          >
            Acknowledge
          </button>
          <button
            type="button"
            class="btn gilt"
            :disabled="busy || alert.status === 'RESOLVED'"
            @click="resolve"
          >
            Resolve
          </button>
        </footer>
      </aside>
    </div>
  </Teleport>
</template>

<style scoped>
.overlay {
  position: fixed;
  inset: 0;
  z-index: 70;
  background: rgba(4, 7, 12, 0.62);
  display: flex;
  justify-content: flex-end;
  animation: fade 0.2s ease both;
}

.drawer {
  width: min(420px, 100%);
  height: 100%;
  background: linear-gradient(180deg, #171e2a, #0e131c);
  border-left: 1px solid var(--gilt-dim);
  box-shadow: -16px 0 40px rgba(0, 0, 0, 0.45);
  display: flex;
  flex-direction: column;
  animation: slide 0.25s ease both;
}

.drawer__head {
  display: flex;
  justify-content: space-between;
  gap: 0.75rem;
  align-items: center;
  padding: 1rem;
  border-bottom: 1px solid var(--edge);
  background: linear-gradient(180deg, rgba(34, 43, 58, 0.95), rgba(20, 26, 36, 0.4));
}

.title {
  display: flex;
  gap: 0.65rem;
  align-items: center;
}

.hex {
  width: 2.3rem;
  height: 2.3rem;
  display: grid;
  place-items: center;
  color: var(--crystal);
  background: rgba(94, 182, 216, 0.08);
  border: 1px solid rgba(94, 182, 216, 0.3);
  clip-path: polygon(50% 0%, 93% 25%, 93% 75%, 50% 100%, 7% 75%, 7% 25%);
}

.eyebrow {
  margin: 0;
  font-size: 0.62rem;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--gilt);
  font-weight: 650;
}

h2 {
  margin: 0.12rem 0 0;
  font-family: var(--font-display);
  font-size: 1.15rem;
  letter-spacing: 0.05em;
  text-transform: capitalize;
}

.x {
  border: 1px solid var(--edge);
  background: rgba(0, 0, 0, 0.25);
  color: var(--text);
  padding: 0.4rem 0.65rem;
  font-size: 0.72rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  font-weight: 650;
}

.drawer__body {
  padding: 1rem;
  overflow: auto;
  flex: 1;
}

.msg {
  margin: 0 0 1rem;
  font-size: 1rem;
  font-weight: 650;
  line-height: 1.4;
}

.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.65rem;
  margin: 0;
}

.grid .wide {
  grid-column: 1 / -1;
}

dt {
  font-size: 0.62rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--muted);
  font-weight: 650;
  margin-bottom: 0.2rem;
}

dd {
  margin: 0;
  padding: 0.45rem 0.55rem;
  border: 1px solid var(--edge);
  background: rgba(0, 0, 0, 0.25);
  font-size: 0.88rem;
}

dd[data-sev='CRITICAL'],
dd[data-sev='HIGH'] {
  color: var(--danger);
  border-color: rgba(208, 101, 95, 0.4);
}

.mono {
  font-family: var(--font-mono);
  font-size: 0.75rem;
  word-break: break-all;
}

.drawer__foot {
  display: flex;
  gap: 0.45rem;
  padding: 0.85rem 1rem;
  border-top: 1px solid var(--edge);
}

.btn {
  flex: 1;
  border: 1px solid var(--edge);
  padding: 0.55rem 0.7rem;
  font-size: 0.72rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  font-weight: 650;
}

.btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.btn.crystal {
  color: var(--crystal);
  background: rgba(94, 182, 216, 0.1);
  border-color: rgba(94, 182, 216, 0.35);
}

.btn.gilt {
  color: #f0e2bd;
  background: rgba(198, 163, 90, 0.12);
  border-color: var(--gilt-dim);
}

@keyframes fade {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slide {
  from {
    transform: translateX(24px);
  }
  to {
    transform: translateX(0);
  }
}
</style>
