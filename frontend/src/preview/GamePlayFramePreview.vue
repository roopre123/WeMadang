<!--
  GamePlayFramePreview.vue — 게임 화면 미리보기용 내부 페이지 (GamePlayPreview의 iframe 안에서 열림)
  접속: /preview/game-play-frame?game=normal|loading|long|noicon&screen=debate|interview&obs=on|off&wide=on|off&theme=light|dark
  공통 프레임(헤더, 푸터)을 직접 그린다 (route meta noFrame).
-->
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'
import GamePlayView from '@/views/GamePlayView.vue'
import BroadcastPanel from '@/components/BroadcastPanel.vue'
import BalanceDebateScreen from '@/components/games/BalanceDebateScreen.vue'
import InterviewScreen from '@/components/games/InterviewScreen.vue'
import { useOverlayStore } from '@/stores/overlay'
import type { Game } from '@/types/game'

const query = useRoute().query

// 방송 패널은 스토어의 표출 URL을 iframe 으로 띄운다. 실제로 열리는 미리보기 경로를 넣는다
useOverlayStore().overlayUrl = '/preview/overlay-idle'

const games: Record<string, Game> = {
  normal: { id: 1, name: '밸런스 토론', description: '', category: 'DEBATE', screen: 'debate', icon: 'scale', color: 'purple' },
  long: { id: 2, name: '유튜브 랭킹 퀴즈 시즌2 — 조회수 순위를 맞혀 보는 대규모 퀴즈 대결', description: '', category: 'QUIZ', screen: 'quiz', icon: 'trophy', color: 'pink' },
  noicon: { id: 3, name: '아이콘 없는 면담', description: '', category: 'INTERVIEW', screen: 'interview', icon: '', color: '' },
}
const key = String(query.game ?? 'normal')
const game: Game | null = key === 'loading' ? null : (games[key] ?? games.normal!)
const wide = ref(query.wide === 'on')
const screenIsInterview = query.screen === 'interview'

onMounted(() => {
  const theme = query.theme
  if (theme === 'light' || theme === 'dark') {
    document.documentElement.dataset.theme = theme
  }
})
</script>

<template>
  <div class="app-layout">
    <AppHeader :wide="wide" :logged-in="true" nickname="스트리머" active-menu="게임 목록" />
    <main class="app-main">
      <!-- App.vue 와 같은 틀 : 게임 화면은 항상 펼침 (meta.panel: 'fixed') -->
      <div class="panel-page">
        <div class="container panel-layout" :class="{ 'is-wide': wide }">
          <div class="panel-page-main">
            <GamePlayView :game="game">
              <template v-if="game">
                <InterviewScreen v-if="screenIsInterview" />
                <BalanceDebateScreen v-else />
              </template>
            </GamePlayView>
          </div>
          <BroadcastPanel
            :open="true"
            :collapsible="false"
            :connected="query.obs !== 'off'"
            :wide="wide"
            @toggle-wide="wide = !wide"
          />
        </div>
      </div>
    </main>
    <AppFooter :wide="wide" />
  </div>
</template>
