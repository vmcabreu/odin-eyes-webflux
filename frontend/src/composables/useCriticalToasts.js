import { ref, watch } from 'vue'

export function useCriticalToasts(lastIncoming) {
  const toasts = ref([])

  function dismiss(id) {
    toasts.value = toasts.value.filter((t) => t.id !== id)
  }

  function pushToast(alert) {
    const severity = (alert.severity || '').toUpperCase()
    if (severity !== 'CRITICAL' && severity !== 'HIGH') return

    const toast = {
      id: `${alert.id}-${Date.now()}`,
      alertId: alert.id,
      severity,
      service: alert.service,
      message: alert.message,
    }
    toasts.value = [toast, ...toasts.value].slice(0, 4)

    window.setTimeout(() => dismiss(toast.id), 5200)
  }

  watch(lastIncoming, (alert) => {
    if (alert) pushToast(alert)
  })

  return { toasts, dismiss, pushToast }
}
