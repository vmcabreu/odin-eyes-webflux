<script setup>
import { onMounted, onUnmounted, ref, watch } from 'vue'
import { fetchOperatorHistory } from '../api/backend'
import FeedIcon from './FeedIcon.vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  operator: { type: String, default: '' },
  refreshKey: { type: Number, default: 0 },
})

const emit = defineEmits(['close'])

const mineOnly = ref(true)
const entries = ref([])
let timer

function formatTime(iso) {
  if (!iso) return '—'
  return new Date(iso).toLocaleTimeString('es-ES', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

async function refresh() {
  if (!props.open) return
  try {
    const op = mineOnly.value ? props.operator : ''
    const list = await fetchOperatorHistory(op)
    entries.value = Array.isArray(list) ? list.slice(0, 40) : []
  } catch {
    
  }
}

function onKey(e) {
  if (e.key === 'Escape') emit('close')
}

watch([() => props.refreshKey, () => props.operator, mineOnly, () => props.open], refresh)

watch(
  () => props.open,
  (open) => {
    if (open) {
      refresh()
      document.addEventListener('keydown', onKey)
    } else {
      document.removeEventListener('keydown', onKey)
    }
  },
)

onMounted(() => {
  if (props.open) {
    refresh()
    document.addEventListener('keydown', onKey)
  }
  timer = setInterval(refresh, 4000)
})

onUnmounted(() => {
  clearInterval(timer)
  document.removeEventListener('keydown', onKey)
})
</script>

<template>
  <Teleport to="body">
    <div v-if="open" class="backdrop" @click.self="emit('close')">
      <section class="modal" role="dialog" aria-modal="true" aria-label="Operator history">
        <header class="modal__head">
          <div class="title">
            <FeedIcon class="thumb" name="journal" :size="32" />
            <div>
              <p class="eyebrow">Ops log</p>
              <h2>Operator history</h2>
            </div>
          </div>
          <div class="head-actions">
            <button type="button" class="toggle" :data-on="mineOnly" @click="mineOnly = !mineOnly">
              {{ mineOnly ? 'Mine' : 'All' }}
            </button>
            <button type="button" class="close" aria-label="Cerrar" @click="emit('close')">×</button>
          </div>
        </header>

        <ul v-if="entries.length" class="list">
          <li v-for="row in entries" :key="row.id" :data-action="row.action">
            <span class="badge">{{ row.action }}</span>
            <div class="grow">
              <p class="msg">{{ row.alertMessage }}</p>
              <p class="meta">{{ row.operator }} · {{ row.service }} · {{ formatTime(row.at) }}</p>
            </div>
          </li>
        </ul>
        <p v-else class="empty">Sin ACK/Resolve todavía. Actúa en el duty feed.</p>
      </section>
    </div>
  </Teleport>
</template>

<style scoped>
.backdrop {
  position: fixed;
  inset: 0;
  z-index: 80;
  display: grid;
  place-items: center;
  padding: 1rem;
  background: rgba(6, 10, 16, 0.72);
  backdrop-filter: blur(3px);
}

.modal {
  width: min(520px, 100%);
  max-height: min(72vh, 640px);
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, #1a2230 0%, #10151e 100%);
  border: 1px solid var(--gilt-dim);
  box-shadow:
    0 18px 48px rgba(0, 0, 0, 0.55),
    inset 0 1px 0 rgba(198, 163, 90, 0.16);
  position: relative;
}

.modal::before,
.modal::after {
  content: '';
  position: absolute;
  width: 12px;
  height: 12px;
  border-color: var(--gilt);
  border-style: solid;
  opacity: 0.9;
}

.modal::before {
  top: 5px;
  left: 5px;
  border-width: 1.5px 0 0 1.5px;
}

.modal::after {
  bottom: 5px;
  right: 5px;
  border-width: 0 1.5px 1.5px 0;
}

.modal__head {
  display: flex;
  justify-content: space-between;
  gap: 0.75rem;
  align-items: center;
  padding: 0.85rem 1rem 0.75rem;
  border-bottom: 1px solid var(--edge);
  flex-shrink: 0;
}

.title {
  display: flex;
  gap: 0.55rem;
  align-items: center;
}

.thumb {
  width: 2.1rem !important;
  height: 2.1rem !important;
}

.eyebrow {
  margin: 0;
  font-size: 0.58rem;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--gilt);
}

h2 {
  margin: 0.1rem 0 0;
  font-family: var(--font-display);
  font-size: 1.05rem;
  font-weight: 600;
}

.head-actions {
  display: flex;
  gap: 0.4rem;
  align-items: center;
}

.toggle,
.close {
  border: 1px solid var(--gilt-dim);
  background: transparent;
  color: var(--gilt);
  font-family: var(--font-mono);
  cursor: pointer;
}

.toggle {
  font-size: 0.65rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  padding: 0.28rem 0.5rem;
}

.toggle[data-on='true'] {
  border-color: var(--gilt);
  background: rgba(198, 163, 90, 0.12);
}

.close {
  width: 2rem;
  height: 2rem;
  font-size: 1.25rem;
  line-height: 1;
  display: grid;
  place-items: center;
  border-color: var(--edge);
  color: var(--muted);
}

.close:hover {
  border-color: var(--gilt-dim);
  color: var(--text);
}

.list {
  list-style: none;
  margin: 0;
  padding: 0.65rem 0.85rem 0.9rem;
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  overflow: auto;
  min-height: 0;
}

.list li {
  display: flex;
  gap: 0.5rem;
  align-items: flex-start;
  padding: 0.45rem 0.5rem;
  border: 1px solid rgba(58, 69, 88, 0.5);
  background: rgba(0, 0, 0, 0.2);
}

.badge {
  font-family: var(--font-mono);
  font-size: 0.58rem;
  letter-spacing: 0.08em;
  padding: 0.18rem 0.35rem;
  border: 1px solid var(--edge);
  color: var(--gilt);
  flex-shrink: 0;
}

li[data-action='RESOLVE'] .badge {
  color: #8fd4a0;
  border-color: rgba(143, 212, 160, 0.35);
}

.grow {
  min-width: 0;
}

.msg {
  margin: 0;
  font-size: 0.82rem;
  line-height: 1.35;
}

.meta {
  margin: 0.18rem 0 0;
  font-family: var(--font-mono);
  font-size: 0.62rem;
  color: var(--muted);
}

.empty {
  margin: 0;
  padding: 1.4rem 1rem;
  font-size: 0.82rem;
  color: var(--muted);
  text-align: center;
}
</style>
