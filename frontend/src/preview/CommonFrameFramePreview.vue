<!--
  CommonFrameFramePreview.vue — 공통 프레임 미리보기용 내부 페이지 (CommonFramePreview의 iframe 안에서 열림)
  접속: /preview/common-frame-frame?nickname=short|long&menu=open|closed&theme=light|dark
  로그인 후 헤더와 푸터를 직접 그린다 (route meta noFrame).
  menu=open 이면 열릴 때 사용자 버튼을 눌러 사용자 메뉴를 연다.
-->
<script setup lang="ts">
import { nextTick, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'

const query = useRoute().query
const nickname = query.nickname === 'long' ? '아주길고엄청긴닉네임테스트입니다열글자넘어요' : '스트리머'
const root = ref<HTMLElement | null>(null)

onMounted(async () => {
  const theme = query.theme
  if (theme === 'light' || theme === 'dark') {
    document.documentElement.dataset.theme = theme
  }
  await nextTick()
  if (query.menu === 'open') root.value?.querySelector<HTMLButtonElement>('.user-btn')?.click()
})
</script>

<template>
  <div ref="root" class="app-layout">
    <AppHeader logged-in :nickname="nickname" active-menu="게임 목록" delay-value="3.2초" />
    <main class="app-main" />
    <AppFooter />
  </div>
</template>
