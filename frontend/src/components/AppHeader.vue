<!--
  AppHeader.vue — 공통 헤더 (조작 화면 전용)

  props:
    loggedIn: boolean         — 로그인 여부 (default: false)
    nickname: string          — 치지직 닉네임 (default: '')
    soundOn: boolean          — 알림 켜짐 여부 (default: true)
    activeMenu: string        — 강조할 메뉴 이름 (default: '')
    delayValue: string | null — 딜레이 보정 값. null이면 '딜레이 미설정' (default: null)
                                (wireframe 기준 추가; props 표 미기재)
    wide: boolean             — 넓게 보기 적용 여부 (default: false). true면 안쪽 폭 1776 (화면 조건은 CSS가 판단)

  emits:
    login               — 로그인 클릭
    logout              — 사용자 메뉴 [로그아웃] 클릭
    withdraw            — 사용자 메뉴 [회원탈퇴] 클릭
    toggle-sound        — 알림 on/off 클릭
    open-delay          — 딜레이 보정 클릭
    navigate(menu)      — 메뉴 클릭 (메뉴 이름 전달)

  사용자 메뉴(로그인 후)의 열림·닫힘은 이 컴포넌트 안에서 처리한다.
  닫힘: 바깥 클릭, Esc, 항목 클릭, 페이지 이동 (docs/design/screens/common-frame.md "사용자 메뉴")
-->
<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import {
  IconBell,
  IconBellOff,
  IconChevronDown,
  IconLogout,
  IconUserCircle,
  IconUserOff,
} from '@tabler/icons-vue'

const props = withDefaults(defineProps<{
  loggedIn?: boolean
  nickname?: string
  soundOn?: boolean
  activeMenu?: string
  delayValue?: string | null
  wide?: boolean
}>(), {
  loggedIn: false,
  nickname: '',
  soundOn: true,
  activeMenu: '',
  delayValue: null,
  wide: false,
})

const emit = defineEmits<{
  login: []
  logout: []
  withdraw: []
  'toggle-sound': []
  'open-delay': []
  navigate: [menu: string]
}>()

const menus = ['게임 목록', '커뮤니티']

/* ---- 사용자 메뉴 ---- */
const userMenuOpen = ref(false)
const userMenuRoot = ref<HTMLElement | null>(null)
const userBtn = ref<HTMLButtonElement | null>(null)

function closeUserMenu() {
  userMenuOpen.value = false
}

function onMenuItem(action: 'logout' | 'withdraw') {
  closeUserMenu()
  if (action === 'logout') emit('logout')
  else emit('withdraw')
}

function onPointerDown(e: PointerEvent) {
  if (userMenuOpen.value && !userMenuRoot.value?.contains(e.target as Node)) closeUserMenu()
}

function onKeydown(e: KeyboardEvent) {
  if (e.key === 'Escape' && userMenuOpen.value) {
    closeUserMenu()
    userBtn.value?.focus()
  }
}

onMounted(() => {
  document.addEventListener('pointerdown', onPointerDown)
  document.addEventListener('keydown', onKeydown)
})

onBeforeUnmount(() => {
  document.removeEventListener('pointerdown', onPointerDown)
  document.removeEventListener('keydown', onKeydown)
})

// 페이지 이동, 로그아웃 상태가 되면 닫는다
const route = useRoute()
watch(() => route.fullPath, closeUserMenu)
watch(() => props.loggedIn, closeUserMenu)
</script>

<template>
  <header class="app-header">
    <div class="header-inner container" :class="{ 'is-wide': wide }">

      <!-- 로고 -->
      <a href="/" class="header-logo" @click.prevent="emit('navigate', '홈')">
        <img src="@/assets/logo.svg" width="28" height="28" alt="" aria-hidden="true">
        <span class="site-name">위마당</span>
      </a>

      <!-- 네비게이션 -->
      <nav class="header-nav">
        <button
          v-for="menu in menus"
          :key="menu"
          class="nav-item"
          :class="{ active: activeMenu === menu }"
          @click="emit('navigate', menu)"
        >
          {{ menu }}
        </button>
      </nav>

      <!-- 로그인 전 -->
      <div v-if="!loggedIn" class="header-actions">
        <button
          class="sound-btn"
          :aria-label="soundOn ? '알림 끄기' : '알림 켜기'"
          @click="emit('toggle-sound')"
        >
          <IconBell v-if="soundOn" size="20" stroke="2" />
          <IconBellOff v-else size="20" stroke="2" />
        </button>

        <button class="btn btn-secondary btn-sm" @click="emit('login')">로그인</button>
      </div>

      <!-- 로그인 후 -->
      <div v-else class="header-actions">
        <div class="delay-group">
          <button class="btn btn-secondary btn-sm" @click="emit('open-delay')">딜레이 보정</button>
          <span class="delay-value" :class="{ 'delay-unset': delayValue === null }">
            {{ delayValue !== null ? `딜레이 ${delayValue}` : '딜레이 미설정' }}
          </span>
        </div>

        <button
          class="sound-btn"
          :aria-label="soundOn ? '알림 끄기' : '알림 켜기'"
          @click="emit('toggle-sound')"
        >
          <IconBell v-if="soundOn" size="20" stroke="2" />
          <IconBellOff v-else size="20" stroke="2" />
        </button>

        <!-- 사용자 버튼 + 사용자 메뉴 -->
        <div ref="userMenuRoot" class="user-menu-wrap">
          <button
            ref="userBtn"
            class="btn btn-sm user-btn"
            :class="{ 'is-open': userMenuOpen }"
            aria-haspopup="menu"
            :aria-expanded="userMenuOpen"
            @click="userMenuOpen = !userMenuOpen"
          >
            <IconUserCircle size="20" stroke="2" />
            <span class="user-nickname">{{ nickname }}</span>
            <IconChevronDown size="16" stroke="2" />
          </button>

          <div v-if="userMenuOpen" class="user-menu" role="menu">
            <p class="user-menu-greeting">{{ nickname }}님 안녕하세요.</p>
            <button class="user-menu-item" role="menuitem" @click="onMenuItem('logout')">
              <IconLogout size="16" stroke="2" />
              <span>로그아웃</span>
            </button>
            <button class="user-menu-item user-menu-item-danger" role="menuitem" @click="onMenuItem('withdraw')">
              <IconUserOff size="16" stroke="2" />
              <span>회원탈퇴</span>
            </button>
          </div>
        </div>
      </div>

    </div>
  </header>
</template>

<style scoped>
.app-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: var(--header-height);
  background: var(--color-background);
  border-bottom: 1px solid var(--color-border);
  z-index: 100;
}

.header-inner {
  display: flex;
  align-items: center;
  height: 100%;
  gap: var(--space-5);
}

/* 로고 */
.header-logo {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  text-decoration: none;
  flex-shrink: 0;
}

.site-name {
  font-size: var(--font-size-subheading);
  font-weight: var(--font-weight-bold);
  color: var(--color-text);
}

/* 네비게이션 */
.header-nav {
  flex: 1;
  display: flex;
  align-items: center;
  gap: var(--space-5);
}

.nav-item {
  position: relative;
  padding-bottom: var(--space-1);
  font-size: var(--font-size-body);
  font-weight: var(--font-weight-normal);
  color: var(--color-text-sub);
  background: none;
  border: none;
  cursor: pointer;
  transition: color 0.15s;
}

.nav-item:hover {
  color: var(--color-text);
}

.nav-item.active {
  font-weight: var(--font-weight-bold);
  color: var(--color-text);
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: var(--gradient-bridge);
  border-radius: 1px;
}

/* 오른쪽 액션 영역 */
.header-actions {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  flex-shrink: 0;
}

/* 딜레이 그룹 */
.delay-group {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.delay-value {
  font-size: var(--font-size-small);
  color: var(--color-text);
  white-space: nowrap;
}

.delay-unset {
  color: var(--color-text-sub);
}

/* 알림 버튼 */
.sound-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--color-surface);
  border: none;
  cursor: pointer;
  color: var(--color-text);
  flex-shrink: 0;
  transition: filter 0.15s;
}

.sound-btn:hover {
  filter: brightness(0.93);
}

/* 사용자 버튼 */
.user-menu-wrap {
  position: relative;
}

.user-btn {
  background: transparent;
  border: 1px solid var(--color-border);
  color: var(--color-text);
}

.user-btn:hover,
.user-btn.is-open {
  background: var(--color-surface);
}

.user-btn svg {
  flex-shrink: 0;
}

.user-nickname {
  max-width: 160px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 사용자 메뉴 */
.user-menu {
  position: absolute;
  top: calc(100% + var(--space-2));
  right: 0;
  width: 200px;
  padding: var(--space-2);
  background: var(--color-background);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-card);
}

.user-menu-greeting {
  margin-bottom: var(--space-2);
  padding: var(--space-2);
  border-bottom: 1px solid var(--color-border);
  font-size: var(--font-size-small);
  color: var(--color-text-sub);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-menu-item {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  width: 100%;
  height: 40px;
  padding: 0 var(--space-2);
  border: none;
  border-radius: var(--radius-btn);
  background: none;
  font-family: var(--font-family);
  font-size: var(--font-size-small);
  color: var(--color-text);
  text-align: left;
  cursor: pointer;
}

.user-menu-item:hover {
  background: var(--color-surface);
}

.user-menu-item-danger {
  color: var(--color-error);
}

/* 반응형: 768 ~ 1279 */
@media (max-width: 1279px) {
  .header-inner {
    gap: var(--space-3);
  }

  .header-nav {
    gap: var(--space-3);
  }

  .header-actions {
    gap: var(--space-2);
  }

  .user-nickname {
    max-width: 100px;
  }

  .delay-group {
    gap: var(--space-1);
  }
}
</style>
