<!--
  GameSelectFramePreview.vue — 게임 목록 화면 미리보기용 내부 페이지 (GameSelectPreview의 iframe 안에서 열림)
  접속: /preview/game-select-frame?state=guest|open|closed|empty&theme=light|dark&data=basic|one|many&obs=on|off&url=short|long&wide=on|off
  공통 프레임(헤더, 푸터)을 직접 그린다 (route meta noFrame).
  가짜 데이터와, 분류·정렬·검색·페이지·패널 접기를 눌러 볼 수 있게 하는 임시 처리만 여기에 있다 (실제 동작은 개발자가 연결).
-->
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'
import GameSelectView from '@/views/GameSelectView.vue'
import BroadcastPanel from '@/components/BroadcastPanel.vue'
import { useOverlayStore } from '@/stores/overlay'
import type { GameCategory, GameSort } from '@/types/game'
import { makeGames } from './sampleGames'

const query = useRoute().query
const state = String(query.state ?? 'guest')
const dataSize = String(query.data ?? 'basic')

const PAGE_SIZE = 9

const total = dataSize === 'one' ? 6 : dataSize === 'many' ? 100 : 21
const allGames = makeGames(total)

const category = ref<GameCategory | null>(null)
const sort = ref<GameSort>('DEFAULT')
const keyword = ref(state === 'empty' ? '없는 게임 이름' : '')
const page = ref(1)
const panelOpen = ref(state !== 'closed')
const wide = ref(query.wide === 'on')
const loggedIn = state !== 'guest'
// 펼침 = 로그인 + 패널 펼침 (게임 목록은 접기 가능)
const panelExpanded = computed(() => loggedIn && panelOpen.value)

// 인기순용 가짜 플레이 수 (같으면 정해 둔 순서)
const plays = (id: number) => (id * 7) % 13

const filtered = computed(() => {
  const list = allGames.filter(
    (g) => (!category.value || g.category === category.value) && g.name.includes(keyword.value),
  )
  return sort.value === 'POPULAR' ? [...list].sort((a, b) => plays(b.id) - plays(a.id) || a.id - b.id) : list
})
const totalPages = computed(() => Math.max(Math.ceil(filtered.value.length / PAGE_SIZE), 1))
const games = computed(() => filtered.value.slice((page.value - 1) * PAGE_SIZE, page.value * PAGE_SIZE))

function onChangeCategory(value: GameCategory | null) {
  category.value = value
  page.value = 1
}

function onChangeSort(value: GameSort) {
  sort.value = value
  page.value = 1
}

function onSearch(value: string) {
  keyword.value = value
  page.value = 1
}

// 방송 패널은 표출 URL을 overlay 스토어에서 읽어 iframe 으로 띄운다.
// 미리보기에서는 실제로 열리는 미리보기 경로를 스토어에 직접 넣는다 (?url=long 은 긴 쿼리를 붙인 긴 주소)
useOverlayStore().overlayUrl = query.url === 'long'
  ? '/preview/overlay-idle?pad=' + 'aB3dE5fG7hJ9kL1mN3pQ5rS7tU9vW1xY3zA5bC7dE9fG1hJ3kL5mN7pQ9rS'
  : '/preview/overlay-idle'

onMounted(() => {
  const theme = query.theme
  if (theme === 'light' || theme === 'dark') {
    document.documentElement.dataset.theme = theme
  }
})
</script>

<template>
  <div class="app-layout">
    <AppHeader
      :wide="wide && panelExpanded"
      :logged-in="loggedIn"
      nickname="스트리머"
      active-menu="게임 목록"
    />
    <main class="app-main">
      <!-- App.vue 와 같은 틀 : .panel-page > .container(.panel-layout / .is-wide) > .panel-page-main + BroadcastPanel -->
      <div class="panel-page">
        <div
          class="container"
          :class="{ 'panel-layout': panelExpanded, 'is-wide': panelExpanded && wide }"
        >
          <div class="panel-page-main">
            <GameSelectView
              :games="games"
              :category="category"
              :sort="sort"
              :keyword="keyword"
              :page="page"
              :total-pages="totalPages"
              @change-category="onChangeCategory"
              @change-sort="onChangeSort"
              @search="onSearch"
              @change-page="page = $event"
            />
          </div>
          <BroadcastPanel
            v-if="loggedIn"
            :open="panelOpen"
            :connected="query.obs !== 'off'"
            :wide="wide"
            @toggle="panelOpen = !panelOpen"
            @toggle-wide="wide = !wide"
          />
        </div>
      </div>
    </main>
    <AppFooter :wide="wide && panelExpanded" />
  </div>
</template>
