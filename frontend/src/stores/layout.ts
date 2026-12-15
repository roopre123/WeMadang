import { ref } from 'vue'
import { defineStore } from 'pinia'

const STORAGE_KEY = 'wemadang.wide'

export const useLayoutStore = defineStore('layout', () => {
  const wide = ref(loadWide())

  function toggleWide() {
    wide.value = !wide.value
    try {
      localStorage.setItem(STORAGE_KEY, String(wide.value))
    } catch {}
  }

  const panelOpen = ref(true)

  function togglePanel() {
    panelOpen.value = !panelOpen.value
  }

  return { wide, toggleWide, panelOpen, togglePanel }
})

function loadWide(): boolean {
  try {
    return localStorage.getItem(STORAGE_KEY) === 'true'
  } catch {
    return false
  }
}
