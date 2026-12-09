<!--
  OverlayKeyChangeConfirmFramePreview.vue — 방송 화면 주소 변경 확인 모달 미리보기용 내부 페이지 (OverlayKeyChangeConfirmPreview의 iframe 안에서 열림)
  접속: /preview/overlay-key-change-confirm-frame?submitting=on|off&theme=light|dark
  로그인 후 헤더, 푸터와 열린 모달을 직접 그린다 (route meta noFrame). 모달은 항상 열려 있다.
-->
<script setup lang="ts">
import { onMounted } from 'vue'
import { useRoute } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'
import AppModal from '@/components/AppModal.vue'
import OverlayKeyChangeConfirmModal from '@/components/OverlayKeyChangeConfirmModal.vue'

const query = useRoute().query
const submitting = query.submitting === 'on'

onMounted(() => {
  const theme = query.theme
  if (theme === 'light' || theme === 'dark') {
    document.documentElement.dataset.theme = theme
  }
})
</script>

<template>
  <div class="app-layout">
    <AppHeader logged-in nickname="스트리머" active-menu="게임 목록" delay-value="3.2초" />
    <main class="app-main" />
    <AppFooter />
    <AppModal :open="true" @close="() => {}">
      <OverlayKeyChangeConfirmModal :submitting="submitting" />
    </AppModal>
  </div>
</template>
