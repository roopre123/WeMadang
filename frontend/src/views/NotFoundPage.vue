<script setup lang="ts">
import ErrorView from '@/views/ErrorView.vue'

import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useLayoutStore } from '@/stores/layout'
import { onBeforeUnmount, watchEffect } from 'vue'

const router = useRouter()
const auth = useAuthStore()
const layout = useLayoutStore()

watchEffect(() => {
  layout.panelShown = auth.loggedIn
})

onBeforeUnmount(() => {
  layout.panelShown = false
})
</script>

<template>
  <error-view
    type="not-found-page"
    :logged-in="auth.loggedIn"
    @go-home="router.push('/')"
    :wide="layout.wide"
    @toggle-wide="layout.toggleWide"
  />
</template>
