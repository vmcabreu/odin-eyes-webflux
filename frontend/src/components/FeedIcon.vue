<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  name: { type: String, required: true },
  size: { type: [Number, String], default: 28 },
})

const aliases = {
  levelup: 'levelup',
  maxlevel: 'maxlevel',
  'dungeon-clear': 'dungeon-clear',
  boss: 'boss',
  wipe: 'wipe',
  drop: 'drop',
  anomaly: 'anomaly',
  arena: 'arena',
  achievement: 'achievement',
  guild: 'guild',
  craft: 'craft',
  journal: 'journal',
  all: 'all',
  signal: 'signal',
  party: 'party',
  rankings: 'rankings',
  character: 'character',
  operator: 'operator',
  open: 'open',
  critical: 'critical',
  ack: 'ack',
  closed: 'closed',
  total: 'total',
  bolt: 'bolt',
  economy: 'gil',
  accesorie: 'accessory',
  belt: 'waist',
  'White Mage': 'job-whm',
  Scholar: 'job-sch',
  Dragoon: 'job-drg',
  Ranger: 'job-rng',
  Guardian: 'job-gdn',
  Ninja: 'job-nin',
  Adventurer: 'job-adv',
}

const failed = ref(false)
const key = computed(() => aliases[props.name] || props.name)

const file = computed(() => {
  if (failed.value) return '/media/ff/help.png?v=18'
  return `/media/ff/${key.value}.png?v=18`
})

const dim = computed(() => {
  const n = Number(props.size) || 28
  return `${n}px`
})

watch(
  () => props.name,
  () => {
    failed.value = false
  },
)

function onError() {
  failed.value = true
}
</script>

<template>
  <span class="feed-icon-wrap" :style="{ width: dim, height: dim }">
    <img
      class="feed-icon"
      :src="file"
      :alt="name"
      loading="lazy"
      draggable="false"
      @error="onError"
    />
  </span>
</template>

<style scoped>
.feed-icon-wrap {
  display: inline-grid;
  place-items: center;
  flex-shrink: 0;
  line-height: 0;
}

.feed-icon {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: contain;
  object-position: center;
  image-rendering: auto;
  
  transform: scale(1.06);
  transform-origin: center;
}
</style>
