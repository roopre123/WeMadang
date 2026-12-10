<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'

import OverlayIdle from '@/components/overlay/OverlayIdle.vue'

const key = String(useRoute().params.key)

const status = ref<'checking' | 'ok' | 'invalid'>('checking')

let retryTimer: ReturnType<typeof setTimeout> | undefined

async function checkKey() {
  try {
    const res = await fetch('/api/overlay/' + encodeURIComponent(key))

    if (res.ok) {
      status.value = 'ok'
      return
    }

    if (res.status === 404) {
      status.value = 'invalid'
      return
    }
  } catch {}

  // 5초 뒤 다시 확인
  retryTimer = setTimeout(checkKey, 5000)
}

onMounted(checkKey)

onBeforeUnmount(() => clearTimeout(retryTimer))
</script>
<template>
  <OverlayIdle :invalid-key="status === 'invalid'" />
</template>
