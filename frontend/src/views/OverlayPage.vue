<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'

import type { Client } from '@stomp/stompjs'
import { createStompClient } from '@/api/stomp'

import OverlayIdle from '@/components/overlay/OverlayIdle.vue'
import type { OverlayMessage } from '@/types/overlay'

const key = String(useRoute().params.key)
const status = ref<'checking' | 'ok' | 'invalid'>('checking')
let retryTimer: ReturnType<typeof setTimeout> | undefined

let client: Client | undefined

function connect() {
  client = createStompClient()

  client.onConnect = () => {
    client?.subscribe('/topic/overlay/' + key, (message) => {
      const data = JSON.parse(message.body) as OverlayMessage

      // 주소가 변경되면 지금 연결은 더이상 쓸 수 없어져서 다 버림
      if (data.type === 'KEY_CHANGED') {
        status.value = 'invalid'
        client?.deactivate()
      }
    })
  }
  // 실제 연결 시작
  client.activate()
}

async function checkKey() {
  try {
    const res = await fetch('/api/overlay/' + encodeURIComponent(key))

    if (res.ok) {
      status.value = 'ok'
      connect()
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

onBeforeUnmount(() => {
  clearTimeout(retryTimer)
  // 연결 끊고 다시 연결도 멈춤
  client?.deactivate()
})
</script>
<template>
  <OverlayIdle :invalid-key="status === 'invalid'" />
</template>
