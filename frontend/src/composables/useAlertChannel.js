import { onMounted, onUnmounted, ref, unref, watch } from 'vue'
import { getToken } from '../api/backend'

export function useAlertChannel(defaultChannel = 'websocket', operatorRef = null) {
  const channel = ref(defaultChannel)
  const alerts = ref([])
  const connected = ref(false)
  const error = ref(null)
  const lastIncoming = ref(null)
  const operators = ref([])

  let eventSource
  let socket
  let liveReady = false
  let readyTimer

  function currentOperator() {
    const value = operatorRef ? unref(operatorRef) : 'anonymous'
    return (value || 'anonymous').trim() || 'anonymous'
  }

  function sendHello() {
    if (!socket || socket.readyState !== WebSocket.OPEN) return
    socket.send(JSON.stringify({ type: 'HELLO', operator: currentOperator() }))
  }

  function upsertAlert(alert) {
    const idx = alerts.value.findIndex((a) => a.id === alert.id)
    const isNew = idx === -1

    if (isNew) {
      alerts.value = [alert, ...alerts.value].slice(0, 120)
    } else {
      const next = alerts.value.slice()
      next[idx] = alert
      next.sort(
        (a, b) =>
          new Date(b.updatedAt || b.createdAt) - new Date(a.updatedAt || a.createdAt),
      )
      alerts.value = next
    }

    if (liveReady && isNew) {
      lastIncoming.value = alert
    }
  }

  function handlePayload(raw) {
    try {
      const data = JSON.parse(raw)
      if (data?.type === 'PRESENCE' && Array.isArray(data.payload)) {
        operators.value = data.payload
        return
      }
      if (data?.id && data?.severity) {
        upsertAlert(data)
      }
    } catch {
      error.value = `No se pudo parsear el evento (${channel.value})`
    }
  }

  function armLiveWindow() {
    liveReady = false
    clearTimeout(readyTimer)
    readyTimer = setTimeout(() => {
      liveReady = true
    }, 900)
  }

  function disconnect() {
    clearTimeout(readyTimer)
    liveReady = false
    if (eventSource) {
      eventSource.close()
      eventSource = undefined
    }
    if (socket) {
      socket.onopen = null
      socket.onmessage = null
      socket.onerror = null
      socket.onclose = null
      if (socket.readyState === WebSocket.OPEN || socket.readyState === WebSocket.CONNECTING) {
        socket.close()
      }
      socket = undefined
    }
    connected.value = false
  }

  function withToken(path) {
    const token = getToken()
    if (!token) return path
    const join = path.includes('?') ? '&' : '?'
    return `${path}${join}token=${encodeURIComponent(token)}`
  }

  function connectSse() {
    operators.value = []
    eventSource = new EventSource(withToken('/api/alerts/stream'))
    eventSource.onopen = () => {
      connected.value = true
      error.value = null
      armLiveWindow()
    }
    eventSource.onmessage = (event) => handlePayload(event.data)
    eventSource.onerror = () => {
      connected.value = false
      error.value = 'SSE desconectado — ¿backend en :8080?'
    }
  }

  function connectWebSocket() {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const url = withToken(`${protocol}//${window.location.host}/ws/alerts`)
    socket = new WebSocket(url)

    socket.onopen = () => {
      connected.value = true
      error.value = null
      armLiveWindow()
      sendHello()
    }
    socket.onmessage = (event) => handlePayload(event.data)
    socket.onerror = () => {
      error.value = 'WebSocket error — ¿backend en :8080?'
    }
    socket.onclose = () => {
      connected.value = false
      if (!error.value) error.value = 'WebSocket cerrado'
    }
  }

  function connect() {
    disconnect()
    error.value = null
    if (channel.value === 'sse') connectSse()
    else connectWebSocket()
  }

  function clearAlerts() {
    alerts.value = []
  }

  function setChannel(next) {
    if (next === channel.value) return
    channel.value = next
  }

  watch(channel, () => connect())
  if (operatorRef) {
    watch(operatorRef, () => sendHello())
  }
  onMounted(connect)
  onUnmounted(disconnect)

  return {
    channel,
    alerts,
    connected,
    error,
    lastIncoming,
    operators,
    connect,
    disconnect,
    clearAlerts,
    setChannel,
  }
}
