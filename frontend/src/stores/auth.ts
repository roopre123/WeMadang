import { ref } from 'vue'
import { defineStore } from 'pinia'
import { csrfHeaders } from '@/api/csrf'
import { useOverlayStore } from '@/stores/overlay'

export const useAuthStore = defineStore('auth', () =>{
  const loggedIn = ref(false)
  const channelName = ref('')
  const loginConfirmOpen = ref(false)
  const withdrawConfirmOpen = ref(false)
  const withdrawSubmitting = ref(false)

  let pendingReturnToPath = '/'
  let pendingReturnFromPath = '/'

  // 채널명 조회
  async function fetchMe() {
    const res = await fetch('/api/auth/me')
    const data = await res.json()

    loggedIn.value = data.loggedIn
    channelName.value = data.channelName ?? ''
  }

  // 로그인: 바로 가지 않고 확인 모달을 연다
  function login(returnToPath: string = window.location.pathname + window.location.search,
                 returnFromPath: string = window.location.pathname + window.location.search) {
    pendingReturnToPath = returnToPath
    pendingReturnFromPath = returnFromPath
    loginConfirmOpen.value = true
  }

  // 모달 [확인]: 치지직 로그인 이동
  function confirmLogin() {
    loginConfirmOpen.value = false
    window.location.href =
      '/api/auth/chzzk/login?returnToPath=' + encodeURIComponent(pendingReturnToPath)
    + '&returnFromPath=' + encodeURIComponent(pendingReturnFromPath)
  }

  // 모달 [취소] / 배경/ x: 닫기만
  function cancelLogin() {
    loginConfirmOpen.value = false
  }

  // 로그아웃
  async function logout(): Promise<boolean> {
    try{
      const res = await fetch('/api/auth/logout', { method: 'POST', headers: csrfHeaders() })
      if(!res.ok) return false
    } catch {
      return false
    }
    // 로그아웃 하면 가지고 있던 키 지우기 위함!
    useOverlayStore().clear()
    loggedIn.value = false
    channelName.value = ''
    return true
  }

  function openWithdraw() {
    withdrawConfirmOpen.value = true
  }

  function cancelWithdraw() {
    if(withdrawSubmitting.value) return
    withdrawConfirmOpen.value = false
  }

  async function withdraw(): Promise<string | null> {
    withdrawSubmitting.value = true
    try{
      const res = await fetch('/api/auth/withdraw', {method : 'DELETE', headers: csrfHeaders()})
      if(!res.ok) return null
      const { redirect } = await res.json()

      useOverlayStore().clear()
      loggedIn.value = false
      channelName.value = ''
      withdrawConfirmOpen.value = false
      return redirect
    } catch {
      return null
    } finally {
      withdrawSubmitting.value = false
    }
  }

  return {
    loggedIn,
    channelName,
    login,
    logout,
    fetchMe,
    confirmLogin,
    cancelLogin,
    loginConfirmOpen,
    withdrawConfirmOpen,
    withdrawSubmitting,
    openWithdraw,
    cancelWithdraw,
    withdraw
  }
})
