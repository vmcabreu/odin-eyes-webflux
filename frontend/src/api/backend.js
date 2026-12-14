const TOKEN_KEY = 'realmops.token'
const jsonHeaders = { 'Content-Type': 'application/json' }

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token) {
  if (token) localStorage.setItem(TOKEN_KEY, token)
  else localStorage.removeItem(TOKEN_KEY)
}

function authHeaders(extra = {}) {
  const token = getToken()
  return {
    ...extra,
    ...(token ? { 'X-Realm-Token': token } : {}),
  }
}

async function parseError(res, fallback) {
  try {
    const body = await res.json()
    if (body?.message) return body.message
  } catch {
    
  }
  return `${fallback} ${res.status}`
}

export async function login(username, password) {
  const res = await fetch('/api/auth/login', {
    method: 'POST',
    headers: jsonHeaders,
    body: JSON.stringify({ username, password }),
  })
  if (!res.ok) throw new Error(await parseError(res, 'Login error'))
  const data = await res.json()
  setToken(data.token)
  return data
}

export async function fetchMe() {
  const res = await fetch('/api/auth/me', { headers: authHeaders() })
  if (!res.ok) throw new Error(await parseError(res, 'Session error'))
  return res.json()
}

export async function logout() {
  try {
    await fetch('/api/auth/logout', { method: 'POST', headers: authHeaders() })
  } finally {
    setToken('')
  }
}

export async function fetchDashboard(characterId) {
  const res = await fetch(`/api/bff/characters/${encodeURIComponent(characterId)}`, {
    headers: authHeaders(),
  })
  if (!res.ok) throw new Error(`BFF error ${res.status}`)
  return res.json()
}

export async function fetchAdventurers() {
  const res = await fetch('/api/bff/adventurers', { headers: authHeaders() })
  if (!res.ok) throw new Error(`Adventurers error ${res.status}`)
  return res.json()
}

export async function fetchStats() {
  const res = await fetch('/api/alerts/stats', { headers: authHeaders() })
  if (!res.ok) throw new Error(`Stats error ${res.status}`)
  return res.json()
}

export async function acknowledgeAlert(id, operator) {
  const res = await fetch(`/api/alerts/${id}/ack`, {
    method: 'POST',
    headers: authHeaders(jsonHeaders),
    body: JSON.stringify({ operator }),
  })
  if (!res.ok) throw new Error(`ACK error ${res.status}`)
  return res.json()
}

export async function resolveAlert(id, operator) {
  const res = await fetch(`/api/alerts/${id}/resolve`, {
    method: 'POST',
    headers: authHeaders(jsonHeaders),
    body: JSON.stringify({ operator }),
  })
  if (!res.ok) throw new Error(`Resolve error ${res.status}`)
  return res.json()
}

export async function fetchSimulatorStatus() {
  const res = await fetch('/api/simulator', { headers: authHeaders() })
  if (!res.ok) throw new Error(`Simulator status ${res.status}`)
  return res.json()
}

export async function startSimulator() {
  const res = await fetch('/api/simulator/start', { method: 'POST', headers: authHeaders() })
  if (!res.ok) throw new Error(`Simulator start ${res.status}`)
  return res.json()
}

export async function stopSimulator() {
  const res = await fetch('/api/simulator/stop', { method: 'POST', headers: authHeaders() })
  if (!res.ok) throw new Error(`Simulator stop ${res.status}`)
  return res.json()
}

export async function fetchRankings() {
  const res = await fetch('/api/rankings', { headers: authHeaders() })
  if (!res.ok) throw new Error(`Rankings error ${res.status}`)
  return res.json()
}

export async function fetchOperatorHistory(operator) {
  const q = operator ? `?operator=${encodeURIComponent(operator)}` : ''
  const res = await fetch(`/api/ops/history${q}`, { headers: authHeaders() })
  if (!res.ok) throw new Error(`Ops history ${res.status}`)
  return res.json()
}
