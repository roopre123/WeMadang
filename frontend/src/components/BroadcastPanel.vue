<!--
  BroadcastPanel.vue — 방송 패널 (송출용 화면 미리보기). 로그인 후에만 쓴다
  screens/broadcast-panel.md

  store:
    overlay               — 표출 URL(overlayUrl), [복사](copyUrl), [주소 변경](openChange)를 직접 씀

  props:
    open: boolean         — 펼침 여부 (default: true)
    connected: boolean    — OBS 연결 여부 (default: false)
    collapsible: boolean  — 접기 가능 여부. false면 항상 펼침 + [미리보기 접기] 숨김 (default: true)
    wide: boolean         — 넓게 보기 선택 여부 (default: false). 패널 896, 미리보기 864×486.
                            화면 조건(안쪽 폭 1824, 높이 800)은 CSS가 판단하고, 안 맞으면 [넓게 보기] 버튼도 숨김

  미리보기 칸 (576×324): 표출 페이지(overlay 스토어의 overlayUrl)를 iframe(1920×1080)으로 띄워
    OverlayPreviewBox 로 0.3배(넓게 0.45배) 줄여 보여준다. 보기 전용. overlayUrl 이 비어 있으면 iframe 없이 검은 상자.
    슬롯 없음 — 패널을 쓰는 화면은 송출 화면을 따로 넣지 않는다.

  emits:
    toggle                — [미리보기 접기] / 퀵메뉴 버튼 클릭
    toggle-wide           — [넓게 보기] / [기본 크기] 클릭

  놓이는 곳: App.vue 에 하나만 둔다 (개발-45, broadcast-panel.md "놓이는 곳").
    .panel-page > .container(.panel-layout) > .panel-page-main(지금 화면) + BroadcastPanel
  접힘(퀵메뉴 버튼)일 때는 기준이 되는 조상이 .panel-page (position: relative, 화면 폭 전체) 이다 (layout.css .broadcast-quick-wrap).
  펼침일 때는 .panel-layout 의 오른쪽 칸에 들어간다.
-->
<script setup lang="ts">
import { computed } from 'vue'
import {
  IconArrowsHorizontal,
  IconBroadcast,
  IconChevronLeft,
  IconChevronRight,
} from '@tabler/icons-vue'
import OverlayPreviewBox from '@/components/overlay/OverlayPreviewBox.vue'
import { useOverlayStore } from '@/stores/overlay'

const props = withDefaults(
  defineProps<{
    open?: boolean
    connected?: boolean
    collapsible?: boolean
    wide?: boolean
  }>(),
  {
    open: true,
    connected: false,
    collapsible: true,
    wide: false,
  },
)

const emit = defineEmits<{
  toggle: []
  'toggle-wide': []
}>()

const overlay = useOverlayStore()

const expanded = computed(() => props.open || !props.collapsible)
const statusText = computed(() => (props.connected ? 'OBS 연결됨' : 'OBS 연결 안 됨'))
</script>

<template>
  <aside v-if="expanded" class="broadcast-panel panel-sticky" :class="{ 'is-wide': wide }">
    <div class="panel-head">
      <div class="panel-title">
        <h2 class="text-subheading">송출용 화면 미리보기</h2>
        <button class="btn btn-secondary btn-sm wide-toggle" @click="emit('toggle-wide')">
          <IconArrowsHorizontal size="16" stroke="2" />
          {{ wide ? '기본 크기' : '넓게 보기' }}
        </button>
      </div>
      <button v-if="collapsible" class="btn btn-secondary btn-sm" @click="emit('toggle')">
        미리보기 접기
        <IconChevronRight size="16" stroke="2" />
      </button>
    </div>

    <div class="panel-preview">
      <OverlayPreviewBox v-if="overlay.overlayUrl" :wide="wide">
        <iframe
          class="panel-preview-frame"
          :src="overlay.overlayUrl"
          title="송출용 화면 미리보기"
          scrolling="no"
          tabindex="-1"
        />
      </OverlayPreviewBox>
    </div>

    <p class="panel-status text-small">
      <span class="status-dot" :class="connected ? 'status-on' : 'status-off'" />
      <span class="status-text">{{ statusText }}</span>
    </p>

    <div class="panel-url-row">
      <input
        class="input url-input"
        type="text"
        readonly
        :value="overlay.overlayUrl"
        aria-label="표출 URL"
      />
      <button class="btn btn-secondary btn-sm" @click="overlay.copyUrl">복사</button>
      <button class="btn btn-secondary btn-sm" @click="overlay.openChange">주소 변경</button>
    </div>

    <p class="text-small">
      이 주소를 OBS 브라우저 소스에 넣어주세요. 주소가 다른 사람에게 알려졌다면 [주소 변경]을
      눌러주세요.
    </p>
  </aside>

  <div v-else class="broadcast-quick-wrap">
    <button
      class="broadcast-quick"
      aria-label="송출용 화면 미리보기 펼치기"
      @click="emit('toggle')"
    >
      <span class="status-dot" :class="connected ? 'status-on' : 'status-off'" />
      <IconBroadcast size="24" stroke="2" />
      <span class="quick-label">미리보기</span>
      <IconChevronLeft size="16" stroke="2" />
    </button>
  </div>
</template>

<style scoped>
.broadcast-panel {
  display: flex;
  flex-direction: column;
  gap: var(--space-panel);
  padding: var(--space-3);
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-card);
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-2);
}

/* 제목 + (사이 12) [넓게 보기] */
.panel-title {
  display: flex;
  align-items: center;
  gap: var(--space-panel);
  min-width: 0;
}

/* 송출 화면(1920×1080)의 0.3배. 연결 전에는 검은 상자 */
.panel-preview {
  width: var(--preview-w);
  max-width: 100%;
  height: var(--preview-h);
  margin: 0 auto;
  overflow: hidden;
  background: var(--color-preview-bg);
  border-radius: var(--radius-btn);
}

/* 표출 페이지 그대로 1920×1080. 줄이는 건 OverlayPreviewBox, 누를 수 없게 하는 것도 거기(pointer-events) */
.panel-preview-frame {
  display: block;
  width: var(--overlay-width);
  height: var(--overlay-height);
  border: 0;
}

.panel-status {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  color: var(--color-text);
}

.status-dot {
  width: 8px;
  height: 8px;
  flex-shrink: 0;
  border-radius: 50%;
}

.status-on {
  background: var(--color-success);
}
.status-off {
  background: var(--color-error);
}

.panel-url-row {
  display: flex;
  gap: var(--space-2);
}

.url-input {
  flex: 1;
  min-width: 0;
  border-style: dotted;
  text-overflow: ellipsis;
}

/* 접힘 퀵메뉴 버튼 (위치는 layout.css .broadcast-quick-wrap) */
.broadcast-quick {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2);
  width: var(--quick-menu-width);
  padding: var(--space-panel);
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-card);
  color: var(--color-text);
}

.broadcast-quick:hover {
  filter: brightness(0.95);
}

.quick-label {
  font-size: var(--btn-font-sm);
  line-height: 1.3;
}
</style>
