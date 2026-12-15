<!--
  ErrorFramePreview.vue — 에러 화면 미리보기용 내부 페이지 (ErrorPreview의 iframe 안에서 열림)
  접속: /preview/error-frame?type=not-found-page|not-found-game|load-failed&login=on|off&obs=on|off&wide=on|off&theme=light|dark
  공통 프레임(헤더, 푸터)을 직접 그린다 (route meta noFrame).
-->
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'
import ErrorView from '@/views/ErrorView.vue'
import BroadcastPanel from '@/components/BroadcastPanel.vue'
import { useOverlayStore } from '@/stores/overlay'

const query = useRoute().query

// 방송 패널은 스토어의 표출 URL을 iframe 으로 띄운다. 실제로 열리는 미리보기 경로를 넣는다
useOverlayStore().overlayUrl = '/preview/overlay-idle'
const loggedIn = query.login === 'on'
const wide = ref(query.wide === 'on')
const types = ['not-found-page', 'not-found-game', 'load-failed'] as const
const type = types.find((t) => t === query.type) ?? 'not-found-game'

onMounted(() => {
  const theme = query.theme
  if (theme === 'light' || theme === 'dark') {
    document.documentElement.dataset.theme = theme
  }
})
</script>

<template>
  <div class="app-layout">
    <AppHeader :wide="wide && loggedIn" :logged-in="loggedIn" nickname="스트리머" active-menu="" />
    <main class="app-main">
      <!-- App.vue 와 같은 틀 : 에러 화면은 로그인 후 항상 펼침 (meta.panel: 'fixed'), 로그인 전엔 패널 없음 -->
      <div class="panel-page">
        <div class="container" :class="{ 'panel-layout': loggedIn, 'is-wide': loggedIn && wide }">
          <div class="panel-page-main">
            <ErrorView :type="type" />
          </div>
          <BroadcastPanel
            v-if="loggedIn"
            :open="true"
            :collapsible="false"
            :connected="query.obs !== 'off'"
            :wide="wide"
            @toggle-wide="wide = !wide"
          />
        </div>
      </div>
    </main>
    <AppFooter :wide="wide && loggedIn" />
  </div>
</template>
