<!--
  SignupFramePreview.vue — 가입 동의 화면 미리보기용 내부 페이지 (SignupPreview의 iframe 안에서 열림)
  접속: /preview/signup-frame?checked=0|1|2|3&submitting=on|off&theme=light|dark
  공통 프레임(로그인 전 헤더, 푸터)을 직접 그린다 (route meta noFrame).
  체크 상태는 화면 안에서만 관리하므로, 열릴 때 체크박스를 눌러서 checked 개수만큼 채운다.
  위에서부터 순서대로 채운다 (1 = 이용약관, 2 = 이용약관 + 개인정보).
-->
<script setup lang="ts">
import { nextTick, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'
import SignupView from '@/views/SignupView.vue'

const query = useRoute().query
const submitting = query.submitting === 'on'
const checked = Number(query.checked) || 0
const root = ref<HTMLElement | null>(null)

onMounted(async () => {
  const theme = query.theme
  if (theme === 'light' || theme === 'dark') {
    document.documentElement.dataset.theme = theme
  }
  await nextTick()
  root.value
    ?.querySelectorAll<HTMLInputElement>('input[type="checkbox"]')
    .forEach((box, i) => {
      if (i < checked) box.click()
    })
})
</script>

<template>
  <div ref="root" class="app-layout">
    <AppHeader :logged-in="false" active-menu="" />
    <main class="app-main">
      <SignupView :submitting="submitting" />
    </main>
    <AppFooter />
  </div>
</template>
