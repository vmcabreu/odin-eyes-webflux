<script setup>
import { ref } from 'vue'
import { useAuth } from '../composables/useAuth'
import FeedIcon from './FeedIcon.vue'
import RealmArt from './RealmArt.vue'

const emit = defineEmits(['success'])
const { login } = useAuth()

const username = ref('mira')
const password = ref('crystal')
const busy = ref(false)
const error = ref(null)

const accounts = [
  { user: 'mira', pass: 'crystal', label: 'Mira · Duty Lead' },
  { user: 'kael', pass: 'aether', label: 'Kael · Raid Ops' },
  { user: 'nyssa', pass: 'lumen', label: 'Nyssa · Support' },
]

function fill(account) {
  username.value = account.user
  password.value = account.pass
  error.value = null
}

async function submit() {
  busy.value = true
  error.value = null
  try {
    await login(username.value.trim(), password.value)
    emit('success')
  } catch (e) {
    error.value = e.message || 'No se pudo entrar'
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <div class="login">
    <div class="glow" aria-hidden="true">
      <RealmArt name="crystal" :size="220" alt="" />
    </div>
    <section class="card">
      <div class="brand">
        <FeedIcon class="seal" name="logo" :size="96" />
        <div>
          <p class="kicker">Duty Finder · Access Gate</p>
          <h1>Odin's Eye</h1>
        </div>
      </div>

      <p class="lead">Entra con tu sello de operador para abrir el live ops board.</p>

      <form class="form" @submit.prevent="submit">
        <label>
          <span>Operator ID</span>
          <input v-model="username" type="text" autocomplete="username" maxlength="32" required />
        </label>
        <label>
          <span>Crystal Key</span>
          <input v-model="password" type="password" autocomplete="current-password" maxlength="64" required />
        </label>

        <p v-if="error" class="error">{{ error }}</p>

        <button type="submit" class="enter" :disabled="busy">
          <FeedIcon name="bolt" :size="18" />
          {{ busy ? 'Synchronizing…' : 'Enter Duty' }}
        </button>
      </form>

      <div class="hints">
        <p>Demo seals</p>
        <button
          v-for="account in accounts"
          :key="account.user"
          type="button"
          class="hint"
          @click="fill(account)"
        >
          {{ account.label }}
          <code>{{ account.user }} / {{ account.pass }}</code>
        </button>
      </div>
    </section>
  </div>
</template>

<style scoped>
.login {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 1.5rem;
  position: relative;
  overflow: hidden;
}

.glow {
  position: absolute;
  top: 8%;
  right: 6%;
  opacity: 0.28;
  filter: blur(1px) saturate(1.15);
  pointer-events: none;
  animation: float 7s ease-in-out infinite;
}

.glow :deep(.art) {
  width: min(280px, 42vw);
  height: auto;
  aspect-ratio: 1;
}

.card {
  width: min(420px, 100%);
  padding: 1.35rem 1.35rem 1.2rem;
  background: linear-gradient(180deg, rgba(23, 30, 42, 0.94) 0%, rgba(16, 21, 30, 0.96) 100%);
  border: 1px solid var(--edge);
  box-shadow:
    inset 0 1px 0 rgba(198, 163, 90, 0.14),
    0 24px 60px rgba(0, 0, 0, 0.45);
  position: relative;
  z-index: 1;
  animation: rise 0.35s ease both;
  backdrop-filter: blur(6px);
}

.card::before,
.card::after {
  content: '';
  position: absolute;
  width: 12px;
  height: 12px;
  border-color: var(--gilt);
  border-style: solid;
  opacity: 0.9;
}

.card::before {
  top: 5px;
  left: 5px;
  border-width: 1.5px 0 0 1.5px;
}

.card::after {
  bottom: 5px;
  right: 5px;
  border-width: 0 1.5px 1.5px 0;
}

.brand {
  display: flex;
  gap: 0.85rem;
  align-items: center;
}

.seal {
  width: 6rem !important;
  height: 6rem !important;
  filter: drop-shadow(0 0 16px rgba(198, 163, 90, 0.45));
}

.seal :deep(.feed-icon) {
  transform: scale(1.12);
}

.kicker {
  margin: 0;
  font-size: 0.68rem;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: var(--gilt);
  font-weight: 600;
}

h1 {
  margin: 0.1rem 0 0;
  font-family: var(--font-display);
  font-size: 1.85rem;
  letter-spacing: 0.04em;
}

.lead {
  margin: 1rem 0 1.1rem;
  color: var(--muted);
  font-size: 0.92rem;
  line-height: 1.45;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

label {
  display: flex;
  flex-direction: column;
  gap: 0.28rem;
}

label span {
  font-size: 0.62rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--muted);
  font-weight: 600;
}

input {
  border: 1px solid var(--edge);
  background: linear-gradient(180deg, #1c2432, #121821);
  color: var(--text);
  padding: 0.65rem 0.75rem;
  font-family: var(--font-mono);
  font-size: 0.9rem;
  outline: none;
}

input:focus {
  border-color: rgba(94, 182, 216, 0.55);
  box-shadow: inset 0 0 0 1px rgba(94, 182, 216, 0.12);
}

.error {
  margin: 0;
  color: var(--danger);
  font-size: 0.84rem;
}

.enter {
  margin-top: 0.2rem;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.45rem;
  border: 1px solid var(--gilt-dim);
  background: linear-gradient(180deg, rgba(198, 163, 90, 0.3), rgba(198, 163, 90, 0.1));
  color: #f0e2bd;
  padding: 0.7rem 0.9rem;
  font-size: 0.78rem;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  font-weight: 700;
}

.enter:disabled {
  opacity: 0.55;
}

.hints {
  margin-top: 1.1rem;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.hints > p {
  margin: 0;
  font-size: 0.62rem;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--muted);
  font-weight: 600;
}

.hint {
  display: flex;
  justify-content: space-between;
  gap: 0.75rem;
  align-items: center;
  border: 1px solid var(--edge);
  background: rgba(0, 0, 0, 0.22);
  color: var(--text);
  padding: 0.5rem 0.65rem;
  text-align: left;
  font-size: 0.82rem;
}

.hint code {
  color: var(--crystal);
  font-size: 0.72rem;
}

@keyframes rise {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes float {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-12px);
  }
}
</style>
