import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { csrfHeaders } from '@/api/csrf'

export const useDelayStore = defineStore('delay', () => {
  const delayMs = ref<number | null>(null)

  const delayLabel = computed(() =>
    delayMs.value === null ? null : (delayMs.value / 1000).toFixed(1) + '초',
  )

  async function fetchDelay() {
    try {
      const res = await fetch('/api/streamer/delay')
      if (!res.ok) return

      const data = await res.json()
      delayMs.value = data.delayMs
    } catch (e) {
      console.error(e)
    }
  }

  async function saveDelay(seconds: number) {
    try {
      const res = await fetch('/api/streamer/delay', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json', ...csrfHeaders() },
        body: JSON.stringify({ delayMs: Math.round(seconds * 10) * 100 }),
      })
      if (!res.ok) return false

      const data = await res.json()
      delayMs.value = data.delayMs // 서버가 저장한 값으로 → 헤더가 바로 바뀜
      return true
    } catch (e) {
      console.error(e)
      return false
    }
  }

  function clear() {
    delayMs.value = null
  }

  return { delayMs, delayLabel, fetchDelay, saveDelay, clear }
})
