<script setup>
import { onMounted } from 'vue'
import LoginView from './components/LoginView.vue'
import OpsBoard from './components/OpsBoard.vue'
import { useAuth } from './composables/useAuth'

const { authenticated, bootstrapping, bootstrap } = useAuth()

onMounted(() => {
  bootstrap()
})
</script>

<template>
  <div v-if="bootstrapping" class="boot">
    <p>Synchronizing crystal seal…</p>
  </div>
  <OpsBoard v-else-if="authenticated" />
  <LoginView v-else />
</template>

<style scoped>
.boot {
  min-height: 100vh;
  display: grid;
  place-items: center;
  color: var(--muted);
  letter-spacing: 0.12em;
  text-transform: uppercase;
  font-size: 0.78rem;
  font-weight: 600;
}
</style>
