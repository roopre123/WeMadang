<script setup lang="ts">
import { ref, onMounted, watchEffect, onBeforeUnmount } from 'vue'
import GameSelectView from '@/views/GameSelectView.vue'
import OverlayGameSelect from '@/components/overlay/OverlayGameSelect.vue'
import OverlayPreviewBox from '@/components/overlay/OverlayPreviewBox.vue'
import type { Game } from '@/types/game'
import { fetchGames } from '@/api/games'
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'
import { useLayoutStore } from '@/stores/layout'

const router = useRouter()

const auth = useAuthStore()
const layout = useLayoutStore()

const panelOpen = ref(true)
const category = ref('')
const sort = ref('default')
const keyword = ref('')
const page = ref(1)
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
  loadGames()
}

function onChangeSort(value: string) {
  sort.value = value
  page.value = 1
  loadGames()
}

function onSearch(value: string) {
  keyword.value = value
  page.value = 1
  loadGames()
}

function onChangePage(value: number) {
  page.value = value
  loadGames()
}

function onSelectGame(id: number) {
  router.push('/games/' + id)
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
