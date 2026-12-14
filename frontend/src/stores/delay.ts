import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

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

  function clear() {
    delayMs.value = null
  }

  return { delayMs, delayLabel, fetchDelay, clear }
})
