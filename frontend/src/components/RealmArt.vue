<script setup>
defineProps({
  name: { type: String, required: true },
  size: { type: [Number, String], default: 40 },
  alt: { type: String, default: '' },
})

const sources = {
  seal: '/media/crystal-seal.jpg',
  crystal: '/media/crystal-blue.png',
  hex: '/media/crystal-blue.png',
  job: '/media/job-crystal.jpg',
  coffer: '/media/coffer.jpg',
  duty: '/media/duty-icons.jpg',
  bg: '/media/aether-bg.jpg',
}
</script>

<template>
  <img
    class="art"
    :src="sources[name] || sources.crystal"
    :alt="alt"
    :width="size"
    :height="size"
    loading="lazy"
    draggable="false"
  />
</template>

<style scoped>
.art {
  display: block;
  object-fit: cover;
  flex-shrink: 0;
  border: 0;
}
</style>
