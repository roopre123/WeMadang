import { ref } from 'vue'
import { defineStore } from 'pinia'

export const useOverlayStore = defineStore('overlay', () => {

  const overlayUrl = ref('')

  async function fetchOverlayUrl() {

    if(overlayUrl.value){ return }

    const res = await fetch('/api/streamer/overlayKey')

    if(!res.ok) return

    const data = await res.json()

    overlayUrl.value = data.overlayUri
  }

  function clear() {
    overlayUrl.value = ''
  }

  return {
    overlayUrl,
    fetchOverlayUrl,
    clear,
  }
})
