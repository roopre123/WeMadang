<script setup lang="ts">
import SignupView from '@/views/SignupView.vue'
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { csrfHeaders } from '@/api/csrf'

const router = useRouter()

const auth = useAuthStore()

const submitting = ref(false)

async function agree() {
  submitting.value = true
  try {
    const res = await fetch('/api/auth/signup', { method: 'POST', headers: csrfHeaders() })
    if (res.status === 404) {
      await router.replace('/?signup=fail')
      return
    }
    if (!res.ok) throw new Error()
    const { redirect } = await res.json()

    await auth.fetchMe() // 헤더를 로그인 후 모양으로 (이동보다 먼저)
    await router.replace(redirect)
  } catch {
    submitting.value = false // 실패하면 다시 누를 수 있게
  }
}

async function cancel() {
  submitting.value = true
  try {
    const res = await fetch('/api/auth/signup/cancel', { method: 'POST', headers: csrfHeaders() })
    if (res.status === 404) {
      await router.replace('/?signup=fail')
      return
    }
    if (!res.ok) throw new Error()
    const { redirect } = await res.json()

    await router.replace(redirect)
  } catch {
    submitting.value = false
  }
}

onMounted(async () => {
  const res = await fetch('/api/auth/signup')
  if (!res.ok) router.replace('/')
})
</script>
<template>
  <signup-view :submitting @agree="agree" @cancel="cancel" />
</template>
