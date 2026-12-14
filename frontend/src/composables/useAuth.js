import { computed, ref } from 'vue'
import { fetchMe, getToken, login as apiLogin, logout as apiLogout, setToken } from '../api/backend'

const SESSION_KEY = 'realmops.session'

const token = ref(getToken())
const session = ref(readStoredSession())
const bootstrapping = ref(true)
const authError = ref(null)

function readStoredSession() {
  try {
    const raw = localStorage.getItem(SESSION_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

function persistSession(next) {
  session.value = next
  if (next) localStorage.setItem(SESSION_KEY, JSON.stringify(next))
  else localStorage.removeItem(SESSION_KEY)
}

export function useAuth() {
  const authenticated = computed(() => Boolean(token.value && session.value))

  async function bootstrap() {
    bootstrapping.value = true
    authError.value = null
    if (!token.value) {
      persistSession(null)
      bootstrapping.value = false
      return
    }
    try {
      const me = await fetchMe()
      token.value = me.token
      setToken(me.token)
      persistSession({
        operator: me.operator,
        displayName: me.displayName,
        role: me.role,
      })
    } catch {
      token.value = ''
      setToken('')
      persistSession(null)
    } finally {
      bootstrapping.value = false
    }
  }

  async function login(username, password) {
    authError.value = null
    const data = await apiLogin(username, password)
    token.value = data.token
    persistSession({
      operator: data.operator,
      displayName: data.displayName,
      role: data.role,
    })
    return data
  }

  async function logout() {
    await apiLogout()
    token.value = ''
    persistSession(null)
  }

  return {
    token,
    session,
    authenticated,
    bootstrapping,
    authError,
    bootstrap,
    login,
    logout,
  }
}
