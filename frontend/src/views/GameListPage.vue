<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watchEffect } from 'vue'
import GameSelectView from '@/views/GameSelectView.vue'
import type { Game, GameCategory, GameSort } from '@/types/game'
import { fetchGames } from '@/api/games'
import { useRoute, useRouter } from 'vue-router'

import { useAuthStore } from '@/stores/auth'
import { useLayoutStore } from '@/stores/layout'
import { useControlSocketStore } from '@/stores/controlSocket'

const router = useRouter()
const route = useRoute()

const auth = useAuthStore()
const layout = useLayoutStore()
const controlSocket = useControlSocketStore()

const panelOpen = ref(true)

const q = route.query

// 주소 쿼리 값은 정해진 값일 때만 받고, 아니면 기본값 (주소에 아무 값이나 넣어도 서버로 안 가게)
function toCategory(value: unknown): GameCategory | null {
  if (value === 'QUIZ' || value === 'DEBATE' || value === 'INTERVIEW') return value
  return null // 전체
}
function toSort(value: unknown): GameSort {
  return value === 'POPULAR' ? 'POPULAR' : 'DEFAULT'
}

const keyword = ref(typeof q.keyword === 'string' ? q.keyword : '')
const page = ref(Number(q.page) >= 1 ? Number(q.page) : 1)
const games = ref<Game[]>([])
const totalPages = ref(0)
const category = ref<GameCategory | null>(toCategory(q.category))
const sort = ref<GameSort>(toSort(q.sort))

async function loadGames() {
  try {
    const result = await fetchGames({
      category: category.value,
      sort: sort.value,
      keyword: keyword.value,
      page: page.value,
    })
    games.value = result.games
    totalPages.value = result.totalPages
  } catch (e) {
    console.error(e)
  }
}

function sendState() {
  controlSocket.sendGameList({
    category: category.value,
    sort: sort.value,
    keyword: keyword.value,
    page: page.value,
  })
}

onMounted(() => {
  loadGames()
  sendState()
})

function onChangeCategory(value: GameCategory | null) {
  category.value = value
  page.value = 1
  syncQuery()
  loadGames()
  sendState()
}

function onChangeSort(value: GameSort) {
  sort.value = value
  page.value = 1
  syncQuery()
  loadGames()
  sendState()
}

function onSearch(value: string) {
  keyword.value = value
  page.value = 1
  syncQuery()
  loadGames()
  sendState()
}

function onChangePage(value: number) {
  page.value = value
  syncQuery()
  loadGames()
  sendState()
}

function onSelectGame(id: number) {
  router.push('/games/' + id)
}

// 지금 화면 상태를 주소 쿼리에 맞춘다
function syncQuery() {
  router.replace({
    query: {
      category: category.value ?? undefined, // null(전체)이면 주소에서 뺌
      sort: sort.value === 'DEFAULT' ? undefined : sort.value,
      keyword: keyword.value || undefined,
      page: page.value === 1 ? undefined : page.value,
    },
  })
}

watchEffect(() => {
  layout.panelShown = auth.loggedIn && panelOpen.value
})

onBeforeUnmount(() => {
  layout.panelShown = false
})
</script>
<template>
  <GameSelectView
    :games="games"
    :category="category"
    :sort="sort"
    :keyword="keyword"
    :page="page"
    :total-pages="totalPages"
    :logged-in="auth.loggedIn"
    @change-category="onChangeCategory"
    @change-sort="onChangeSort"
    @search="onSearch"
    @change-page="onChangePage"
    @select-game="onSelectGame"
    :panel-open="panelOpen"
    @toggle-panel="panelOpen = !panelOpen"
    :wide="layout.wide"
    @toggle-wide="layout.toggleWide"
  >
  </GameSelectView>
</template>
