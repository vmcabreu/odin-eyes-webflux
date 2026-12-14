<script setup>
import RealmIcon from './RealmIcon.vue'

defineProps({
  toasts: { type: Array, required: true },
})

defineEmits(['dismiss', 'open'])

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
  return known.has(service) ? service : 'critical'
}
</script>

<template>
  <div class="stack" aria-live="assertive">
    <article
      v-for="toast in toasts"
      :key="toast.id"
      class="toast"
      :data-sev="toast.severity"
      @click="$emit('open', toast.alertId)"
    >
      <div class="toast__icon">
        <RealmIcon :name="iconFor(toast.service)" :size="20" />
      </div>
      <div class="toast__body">
        <p class="toast__kicker">{{ toast.severity }} · {{ toast.service }}</p>
        <p class="toast__msg">{{ toast.message }}</p>
      </div>
      <button type="button" class="toast__x" @click.stop="$emit('dismiss', toast.id)">×</button>
    </article>
  </div>
</template>

<style scoped>
.stack {
  position: fixed;
  right: 1rem;
  bottom: 1rem;
  z-index: 80;
  display: flex;
  flex-direction: column;
  gap: 0.55rem;
  width: min(360px, calc(100vw - 2rem));
  pointer-events: none;
}

.toast {
  pointer-events: auto;
  display: grid;
  grid-template-columns: auto 1fr auto;
  gap: 0.65rem;
  align-items: start;
  padding: 0.75rem 0.8rem;
  background: linear-gradient(180deg, #1b2330, #10151e);
  border: 1px solid var(--gilt-dim);
  box-shadow:
    0 12px 28px rgba(0, 0, 0, 0.45),
    inset 0 1px 0 rgba(198, 163, 90, 0.14);
  cursor: pointer;
  animation: slide 0.28s ease both;
}

.toast[data-sev='CRITICAL'] {
  border-color: rgba(208, 101, 95, 0.65);
}

.toast[data-sev='HIGH'] {
  border-color: rgba(208, 164, 90, 0.55);
}

.toast__icon {
  width: 2.2rem;
  height: 2.2rem;
  display: grid;
  place-items: center;
  color: var(--danger);
  background: rgba(208, 101, 95, 0.1);
  border: 1px solid rgba(208, 101, 95, 0.35);
  clip-path: polygon(50% 0%, 93% 25%, 93% 75%, 50% 100%, 7% 75%, 7% 25%);
}

.toast[data-sev='HIGH'] .toast__icon {
  color: var(--warn);
  background: rgba(208, 164, 90, 0.1);
  border-color: rgba(208, 164, 90, 0.35);
}

.toast__kicker {
  margin: 0;
  font-size: 0.62rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--gilt);
  font-weight: 650;
}

.toast__msg {
  margin: 0.2rem 0 0;
  font-size: 0.86rem;
  font-weight: 600;
  line-height: 1.35;
}

.toast__x {
  border: 0;
  background: transparent;
  color: var(--muted);
  font-size: 1.1rem;
  line-height: 1;
  padding: 0;
}

.toast__x:hover {
  color: var(--text);
}

@keyframes slide {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
