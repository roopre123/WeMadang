import { ref } from 'vue'
import { defineStore } from 'pinia'
import { useToastStore } from '@/stores/toast'
import { csrfHeaders } from '@/api/csrf'

export const useOverlayStore = defineStore('overlay', () => {
  const overlayUrl = ref('')
  const changeConfirmOpen = ref(false)
  const changeSubmitting = ref(false)

  async function fetchOverlayUrl() {
    if (overlayUrl.value) {
      return
    }

    const res = await fetch('/api/streamer/overlayKey')

    if (!res.ok) return

    const data = await res.json()

    overlayUrl.value = makeUrl(data.overlayKey)
  }

  function clear() {
    overlayUrl.value = ''
  }

  async function copyUrl() {
    if (!overlayUrl.value) return
    const toast = useToastStore()

    try {
      if (navigator.clipboard) {
        await navigator.clipboard.writeText(overlayUrl.value)
      } else {
        copyByTextarea(overlayUrl.value)
      }
      toast.show('주소를 복사했어요', 'success')
    } catch {
      toast.show('주소를 복사하지 못했어요', 'error')
    }
  }

  function openChange() {
    changeConfirmOpen.value = true
  }

  function cancelChange() {
    if (changeSubmitting.value) return
    changeConfirmOpen.value = false
  }

  async function changeUrl() {
    const toast = useToastStore()
    changeSubmitting.value = true

    try {
      const res = await fetch('/api/streamer/overlayKey', {
        method: 'POST',
        headers: csrfHeaders(),
      })

      if (!res.ok) {
        toast.show('주소를 바꾸지 못했어요', 'error')
        return
      }

      const data = await res.json()
      overlayUrl.value = makeUrl(data.overlayKey)
      changeConfirmOpen.value = false
      toast.show('주소를 바꿨어요. 새 주소를 OBS에 넣어주세요', 'success')
    } catch {
      toast.show('주소를 바꾸지 못했어요', 'error')
    } finally {
      changeSubmitting.value = false
    }
  }

  function makeUrl(key: string) {
    return location.origin + '/overlay/' + key
  }

  // 안 보이는 입력칸에 글자를 넣고 선택한 뒤 '복사' 명령을 실행
  // execCommand는 오래된 기능(deprecated)이지만 http에서도 동작함
  function copyByTextarea(text: string) {
    const textarea = document.createElement('textarea')
    textarea.value = text
    textarea.style.position = 'fixed' // 화면이 스크롤되지 않게
    textarea.style.opacity = '0' // 안 보이게
    document.body.appendChild(textarea)
    textarea.select()
    const ok = document.execCommand('copy')
    document.body.removeChild(textarea) // 쓰고 바로 지움
    if (!ok) throw new Error('copy') // 실패하면 위 catch로 → 실패 토스트
  }

  return {
    overlayUrl,
    fetchOverlayUrl,
    clear,
    copyUrl,
    changeConfirmOpen,
    changeSubmitting,
    openChange,
    cancelChange,
    changeUrl,
  }
})
