<script setup>
import FeedIcon from './FeedIcon.vue'

defineProps({
  stats: { type: Object, default: null },
})

const tiles = [
  { key: 'open', label: 'Open', icon: 'open' },
  { key: 'criticalOpen', label: 'Critical', icon: 'critical', danger: true },
  { key: 'acknowledged', label: 'Acknowledged', icon: 'ack' },
  { key: 'resolved', label: 'Resolved', icon: 'closed' },
  { key: 'total', label: 'Total', icon: 'total' },
]
</script>

<template>
  <section class="stats">
    <article
      v-for="tile in tiles"
      :key="tile.key"
      :class="{ danger: tile.danger }"
    >
      <div class="medallion" :data-icon="tile.icon">
        <FeedIcon :name="tile.icon" :size="tile.icon === 'ack' ? 36 : 28" />
      </div>
      <div>
        <p>{{ tile.label }}</p>
        <strong>{{ stats?.[tile.key] ?? '—' }}</strong>
      </div>
    </article>
  </section>
</template>

<style scoped>
.stats {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 0.55rem;
}

article {
  display: flex;
  gap: 0.65rem;
  align-items: center;
  padding: 0.7rem 0.75rem;
  background: linear-gradient(180deg, var(--panel-2), var(--panel));
  border: 1px solid var(--edge);
  box-shadow: inset 0 1px 0 rgba(198, 163, 90, 0.1);
}

.medallion {
  width: 2.4rem;
  height: 2.4rem;
  display: grid;
  place-items: center;
  flex-shrink: 0;
}

.medallion[data-icon='ack'] {
  width: 2.85rem;
  height: 2.85rem;
}

.medallion :deep(.feed-icon-wrap) {
  width: 2.2rem !important;
  height: 2.2rem !important;
}

.medallion[data-icon='ack'] :deep(.feed-icon-wrap) {
  width: 2.65rem !important;
  height: 2.65rem !important;
}

.medallion[data-icon='ack'] :deep(.feed-icon) {
  transform: scale(1.12);
}

article.danger strong {
  color: var(--danger);
}

p {
  margin: 0;
  font-size: 0.62rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--muted);
  font-weight: 600;
}

strong {
  display: block;
  margin-top: 0.08rem;
  font-family: var(--font-display);
  font-size: 1.35rem;
  letter-spacing: 0.02em;
  font-weight: 600;
}

@media (max-width: 900px) {
  .stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
