import { ref } from 'vue'
import { defineStore } from 'pinia'
import { useToastStore } from '@/stores/toast'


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

  async function copyUrl() {
    if (!overlayUrl.value) return
    const toast = useToastStore()

    try {
      await navigator.clipboard.writeText(overlayUrl.value)
      toast.show('주소를 복사했어요', 'success')
    } catch {
      toast.show('주소를 복사하지 못했어요', 'error')
    }
  }

  return {
    overlayUrl,
    fetchOverlayUrl,
    clear,
    copyUrl,
  }
})
