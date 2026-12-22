import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

// meta.noFrame: true → App.vue가 공통 프레임(헤더, 푸터, 토스트)을 씌우지 않는다 (미리보기, 표출 페이지 전용)
declare module 'vue-router' {
  interface RouteMeta {
    panel?: 'collapsible' | 'fixed'
  }
}
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  // 페이지를 옮기면 맨 위부터 보이게 (뒤로 가기면 보던 위치로)
  scrollBehavior(to, from, savedPosition) {
    return savedPosition ?? { top: 0 }
  },
  routes: [
    {
      path: '/',
      component: () => import('../views/StartView.vue'),
    },
    {
      path: '/games',
      component: () => import('../views/GameListPage.vue'),
      meta: { panel: 'collapsible' },
    },
    {
      path: '/games/:id(\\d+)',
      component: () => import('../views/GamePlayPage.vue'),
      meta: { requiresAuth: true, loginFallback: '/games', panel: 'fixed' },
    },
    {
      path: '/signup',
      component: () => import('../views/SignupPage.vue'),
    },
    {
      path: '/terms',
      component: () => import('../views/LegalPage.vue'),
      // 이 경로로 오면 LegalPage에 doc='terms'를 props로 넘김
      props: { doc: 'terms' },
    },
    {
      path: '/privacy',
      component: () => import('../views/LegalPage.vue'),
      props: { doc: 'privacy' },
    },
    {
      // OBS가 여는 표출 페이지. :key = 주소 끝의 방송 화면 키
      path: '/overlay/:key',
      component: () => import('../views/OverlayPage.vue'),
      // 헤더·푸터·토스트·모달 없이 페이지만 그림
      meta: { noFrame: true },
    },
    {
      path: '/preview/common-frame',
      component: () => import('../preview/CommonFramePreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/common-frame-frame',
      component: () => import('../preview/CommonFrameFramePreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/withdraw-confirm',
      component: () => import('../preview/WithdrawConfirmPreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/withdraw-confirm-frame',
      component: () => import('../preview/WithdrawConfirmFramePreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/legal',
      component: () => import('../preview/LegalPreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/legal-frame',
      component: () => import('../preview/LegalFramePreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/overlay-key-change-confirm',
      component: () => import('../preview/OverlayKeyChangeConfirmPreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/overlay-key-change-confirm-frame',
      component: () => import('../preview/OverlayKeyChangeConfirmFramePreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/delay',
      component: () => import('../preview/DelayPreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/delay-frame',
      component: () => import('../preview/DelayFramePreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/delay-overlay',
      component: () => import('../preview/DelayOverlayPreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/overlay-idle',
      component: () => import('../preview/OverlayIdlePreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/start',
      component: () => import('../preview/StartPreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/start-frame',
      component: () => import('../preview/StartFramePreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/game-select-frame',
      component: () => import('../preview/GameSelectFramePreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/game-select-guest',
      component: () => import('../preview/GameSelectPreview.vue'),
      meta: { noFrame: true, state: 'guest' },
    },
    {
      path: '/preview/game-select-open',
      component: () => import('../preview/GameSelectPreview.vue'),
      meta: { noFrame: true, state: 'open' },
    },
    {
      path: '/preview/game-select-closed',
      component: () => import('../preview/GameSelectPreview.vue'),
      meta: { noFrame: true, state: 'closed' },
    },
    {
      path: '/preview/game-select-empty',
      component: () => import('../preview/GameSelectPreview.vue'),
      meta: { noFrame: true, state: 'empty' },
    },
    {
      path: '/preview/overlay-game-select',
      component: () => import('../preview/OverlayGameSelectPreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/game-play',
      component: () => import('../preview/GamePlayPreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/game-play-frame',
      component: () => import('../preview/GamePlayFramePreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/error',
      component: () => import('../preview/ErrorPreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/error-frame',
      component: () => import('../preview/ErrorFramePreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/signup',
      component: () => import('../preview/SignupPreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/signup-frame',
      component: () => import('../preview/SignupFramePreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/preview/overlay-game-ready',
      component: () => import('../preview/OverlayGameReadyPreview.vue'),
      meta: { noFrame: true },
    },
    {
      path: '/:pathMatch(.*)*',
      component: () => import('../views/NotFoundPage.vue'),
      meta: { panel: 'fixed' },
    },
  ],
})

router.beforeEach(async (to, from) => {
  if (!to.meta.requiresAuth) return
  const auth = useAuthStore()
  if (!auth.loggedIn) await auth.fetchMe()
  if (!auth.loggedIn) {
    const fallback = (to.meta.loginFallback as string) ?? '/'
    const fromPath = from.matched.length ? from.fullPath : fallback
    auth.login(to.fullPath, fromPath)
    return from.matched.length ? false : fallback
  }
})

export default router
