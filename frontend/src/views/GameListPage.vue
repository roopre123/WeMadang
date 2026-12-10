<script setup lang="ts">
import { ref, onMounted, watchEffect, onBeforeUnmount, watch } from 'vue'
import GameSelectView from '@/views/GameSelectView.vue'
import OverlayGameSelect from '@/components/overlay/OverlayGameSelect.vue'
import OverlayPreviewBox from '@/components/overlay/OverlayPreviewBox.vue'
import type { Game } from '@/types/game'
import { fetchGames } from '@/api/games'
import { useRouter, useRoute } from 'vue-router'

import { useAuthStore } from '@/stores/auth'
import { useLayoutStore } from '@/stores/layout'
import { useOverlayStore } from '@/stores/overlay.ts'
import { useToastStore } from '@/stores/toast'

const router = useRouter()
const route = useRoute()

const auth = useAuthStore()
const layout = useLayoutStore()
const overlay = useOverlayStore()
const toast = useToastStore()

const panelOpen = ref(true)

const q = route.query
const category = ref(typeof q.category === 'string' ? q.category : '')
const sort = ref(q.sort === 'POPULAR' ? 'POPULAR' : 'default')
const keyword = ref(typeof q.keyword === 'string' ? q.keyword : '')
const page = ref(Number(q.page) >= 1 ? Number(q.page) : 1)

const games = ref<Game[]>([])
const totalPages = ref(0)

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

onMounted(loadGames)

function onChangeCategory(value: string) {
  category.value = value
  page.value = 1
  syncQuery()
  loadGames()
}

function onChangeSort(value: string) {
  sort.value = value
  page.value = 1
  syncQuery()
  loadGames()
}

function onSearch(value: string) {
  keyword.value = value
  page.value = 1
  syncQuery()
  loadGames()
}

function onChangePage(value: number) {
  page.value = value
  syncQuery()
  loadGames()
}

function onSelectGame(id: number) {
  router.push('/games/' + id)
}

// 지금 화면 상태를 주소 쿼리에 맞춘다
function syncQuery() {
  router.replace({
    query: {
      category: category.value || undefined,
      sort: sort.value === 'default' ? undefined : sort.value,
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

watch(
  () => auth.loggedIn,
  (loggedIn) => {
    if (loggedIn) overlay.fetchOverlayUrl()
  },
  { immediate: true },
)

async function onCopyUrl() {
  if (!overlay.overlayUrl) return

  try {
    await navigator.clipboard.writeText(overlay.overlayUrl)
    toast.show('주소를 복사했어요', 'success')
  } catch {
    toast.show('주소를 복사하지 못했어요', 'error')
  }
}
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
    :overlay-url="overlay.overlayUrl"
    @copy-url="onCopyUrl"
  >
    <template #preview>
      <OverlayPreviewBox :wide="layout.wide">
        <OverlayGameSelect
          :games="games"
          :category="category"
          :sort="sort"
          :page="page"
          :total-pages="totalPages"
        />
      </OverlayPreviewBox>
    </template>
  </GameSelectView>
</template>
