import { computed } from 'vue'
import { useAuth } from './useAuth'

export function useOperator() {
  const { session } = useAuth()
  const operator = computed(() => session.value?.operator || 'ops-anon')
  return { operator }
}
