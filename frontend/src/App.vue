<script setup lang="ts">
import { computed, onMounted, watch } from 'vue'
import { RouterView, useRoute, useRouter } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'
import AppToast from '@/components/AppToast.vue'
import AppModal from '@/components/AppModal.vue'
import LoginConfirmModal from '@/components/LoginConfirmModal.vue'
import WithdrawConfirmModal from '@/components/WithdrawConfirmModal.vue'
import OverlayKeyChangeConfirmModal from '@/components/OverlayKeyChangeConfirmModal.vue'

import { useAuthStore } from '@/stores/auth'
import { useLayoutStore } from '@/stores/layout'
import { useToastStore } from '@/stores/toast'
import { useOverlayStore } from '@/stores/overlay'
import { useControlSocketStore } from '@/stores/controlSocket'
import { useDelayStore } from '@/stores/delay.ts'
import BroadcastPanel from '@/components/BroadcastPanel.vue'
import { useDelayMeasureStore } from '@/stores/delayMeasure.ts'
import DelayModal from '@/components/DelayModal.vue'

const auth = useAuthStore()
const layout = useLayoutStore()
const toast = useToastStore()
const overlay = useOverlayStore()
const controlSocket = useControlSocketStore()
const delay = useDelayStore()
const delayMeasure = useDelayMeasureStore()

const route = useRoute()
const router = useRouter()

// 임시 값: API 연결 전이라 로그인 전 상태와 카운트 0으로 고정. 연결 시 실제 값으로 교체
const visitCount = 0
const playCount = 0
const viewerCount = 0

// App 마운트 시 세션으로 사용자 정보 조회
onMounted(() => auth.fetchMe())

// 로그인 상태 확인하는 부분인데
// 함수에 싸서 넣는거랑 바로 route.query.login 넣는거랑 해석이 다름
// 함수에 싸서 넣으면 사용 방법을 알려주는거고 바로 넣으면 사용해서 주는거라고 보면 편한듯
function getLoginQuery() {
  return route.query.login
}

function getSignUpQuery() {
  return route.query.signup
}

function getWithdrawQuery() {
  return route.query.withdraw
}

function onLoginQueryChange(v: unknown) {
  if (v === 'ok') toast.show('로그인했어요', 'success')
  if (v === 'fail') toast.show('로그인에 실패했어요', 'error')
  if (v) {
    // 현재 주소의 ? 를 복사 이후에 login 결과만 지운다. 그걸 다시 주소로 변경한다
    const query = { ...route.query }
    delete query.login
    router.replace({ query })
  }
}
function onSignUpQueryChange(v: unknown) {
  if (v === 'ok') toast.show('회원가입에 성공했어요', 'success')
  if (v === 'cancel') toast.show('회원가입을 취소했어요', 'success')
  if (v === 'fail') toast.show('회원가입에 실패했어요', 'error')
  if (v) {
    // 현재 주소의 ? 를 복사 이후에 signup 결과만 지운다. 그걸 다시 주소로 변경한다
    const query = { ...route.query }
    delete query.signup
    router.replace({ query })
  }
}
function onWithdrawQueryChange(v: unknown) {
  if (v === 'ok') toast.show('회원 탈퇴에 성공했어요', 'success')
  if (v) {
    const query = { ...route.query }
    delete query.withdraw
    router.replace({ query })
  }
}

watch(getLoginQuery, onLoginQueryChange, { immediate: true })
watch(getSignUpQuery, onSignUpQueryChange, { immediate: true })
watch(getWithdrawQuery, onWithdrawQueryChange, { immediate: true })

async function onLogout() {
  const ok = await auth.logout()
  if (ok) {
    toast.show('로그아웃했어요.', 'success')
    if (route.meta.requiresAuth) router.replace('/games')
  } else toast.show('로그아웃에 실패했어요.', 'error')
}

function onNavigate(menu: string) {
  if (menu === '홈') router.push('/')
  if (menu === '게임 목록') router.push('/games')
  // if (menu === '커뮤니티') "";
}

async function onWithdraw() {
  const redirect = await auth.withdraw()

  if (redirect) router.replace(redirect)
  else toast.show('탈퇴에 실패했어요', 'error')
}

// 지금 보는 약관 문서 (푸터 링크 굵게 표시용)
const activeLegal = computed(() => {
  if (route.path === '/terms') return 'terms'
  if (route.path === '/privacy') return 'privacy'
  return ''
})

const panelMode = computed(() => route.meta.panel)
const showPanel = computed(() => !!panelMode.value && auth.loggedIn)
const panelExpanded = computed(
  () => showPanel.value && (panelMode.value === 'fixed' || layout.panelOpen),
)

watch(
  () => auth.loggedIn,
  async (loggedIn) => {
    if (!loggedIn) {
      controlSocket.disconnect()
      delay.clear()
      delayMeasure.close()
      return
    }
    overlay.fetchOverlayUrl()

    await router.isReady()

    if (route.meta.noFrame) return

    controlSocket.connect()
    delay.fetchDelay()
  },
)
</script>

<template>
  <!-- 미리보기 경로(meta.noFrame)는 자체 프레임을 쓰므로 그대로 출력 -->
  <RouterView v-if="route.meta.noFrame" />

  <div v-else class="app-layout">
    <AppHeader
      :logged-in="auth.loggedIn"
      :nickname="auth.channelName"
      :active-menu="route.path === '/games' ? '게임 목록' : ''"
      @login="auth.login"
      @logout="onLogout"
      @navigate="onNavigate"
      :wide="layout.wide && panelExpanded"
      @withdraw="auth.openWithdraw"
      :delay-value="delay.delayLabel"
      @open-delay="delayMeasure.openModal"
    />

    <main class="app-main">
      <!-- 패널 있는 화면 : 왼쪽은 지금 화면, 오른쪽은 방송 패널 -->
      <!-- 패널이 RouterView 밖에 하나만 있어서, 화면을 옮겨도 패널(미리보기 iframe)은 그대로 남음 -->
      <div v-if="panelMode" class="panel-page">
        <div
          class="container"
          :class="{ 'panel-layout': panelExpanded, 'is-wide': panelExpanded && layout.wide }"
        >
          <!-- 그리드 왼쪽 칸 -->
          <div class="panel-page-main">
            <RouterView />
          </div>

          <!-- 그리드 오른쪽 칸 (접힘이면 퀵메뉴 버튼만, 위치는 .panel-page 기준) -->
          <BroadcastPanel
            v-if="showPanel"
            :open="panelExpanded"
            :collapsible="panelMode === 'collapsible'"
            :wide="layout.wide"
            :connected="controlSocket.obsConnected"
            @toggle="layout.togglePanel"
            @toggle-wide="layout.toggleWide"
          />
        </div>
      </div>

      <!-- 패널 없는 화면 : 지금 그대로 -->
      <RouterView v-else v-slot="{ Component }">
        <component
          :is="Component"
          :visit-count="visitCount"
          :play-count="playCount"
          :viewer-count="viewerCount"
          :logged-in="auth.loggedIn"
          @login="auth.login"
          @show-games="router.push('/games')"
        />
      </RouterView>
    </main>

    <AppFooter :wide="layout.wide && panelExpanded" :active-legal="activeLegal" />

    <AppToast
      v-if="toast.visible"
      :message="toast.message"
      :type="toast.type"
      @hide="toast.visible = false"
    />

    <AppModal :open="auth.loginConfirmOpen" @close="auth.cancelLogin">
      <LoginConfirmModal @cancel="auth.cancelLogin" @confirm="auth.confirmLogin" />
    </AppModal>

    <AppModal :open="auth.withdrawConfirmOpen" @close="auth.cancelWithdraw">
      <WithdrawConfirmModal
        :submitting="auth.withdrawSubmitting"
        @cancel="auth.cancelWithdraw"
        @confirm="onWithdraw"
      ></WithdrawConfirmModal>
    </AppModal>

    <AppModal :open="overlay.changeConfirmOpen" @close="overlay.cancelChange">
      <OverlayKeyChangeConfirmModal
        :submitting="overlay.changeSubmitting"
        @cancel="overlay.cancelChange"
        @confirm="overlay.changeUrl"
      />
    </AppModal>

    <!-- 딜레이 보정 모달 -->
    <AppModal :open="delayMeasure.open" @close="delayMeasure.close">
      <DelayModal
        :step="delayMeasure.step"
        :round="delayMeasure.round"
        :last-seconds="delayMeasure.lastSeconds"
        :fail-reason="delayMeasure.failReason"
        :signal="delayMeasure.signal"
        :connected="controlSocket.obsConnected"
        @cancel="delayMeasure.close"
        @start="delayMeasure.start"
        @seen="delayMeasure.seen"
        :values="delayMeasure.values"
        :result="delayMeasure.result"
        @next="delayMeasure.next"
        @retry="delayMeasure.retry"
        @update:result="delayMeasure.updateResult"
        @save="delayMeasure.save"
      />
    </AppModal>
  </div>
</template>
