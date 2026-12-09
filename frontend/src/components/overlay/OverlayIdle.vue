<!--
  OverlayIdle.vue — 송출 화면: 빈 배경 (표출 화면, 1920×1080 고정)
  screens/overlay.md "빈 배경". 연결 전 / 대기 / 없는 주소 때 보여준다.
  로고와 아래 안내 위치는 다른 송출 화면과 같다 (가운데만 비어 있음).

  props:
    invalidKey: boolean   — 없는 주소 여부 (default: false). true면 왼쪽 아래 안내를 없는 주소 안내로 바꿈

  emits: 없음
-->
<script setup lang="ts">
import { IconLinkOff, IconMessageCircle } from '@tabler/icons-vue'

withDefaults(defineProps<{
  invalidKey?: boolean
}>(), {
  invalidKey: false,
})
</script>

<template>
  <div class="overlay-screen">
    <div class="overlay-content">
      <div class="overlay-logo">
        <img src="@/assets/logo.svg" width="56" height="56" alt="">
        <span>위마당</span>
      </div>

      <div v-if="invalidKey" class="overlay-guide idle-invalid">
        <IconLinkOff size="24" stroke="2" />
        <span>방송 화면 주소가 바뀌었어요. 위마당에서 새 주소를 복사해 OBS에 넣어주세요.</span>
      </div>
      <div v-else class="overlay-guide">
        <IconMessageCircle size="24" stroke="2" />
        <span>치지직 채팅으로 참여해요</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 두 줄로 넘어가면 아이콘은 첫 줄에 맞춘다 */
.idle-invalid {
  align-items: flex-start;
}

.idle-invalid svg {
  flex-shrink: 0;
  margin-top: var(--space-1);
}
</style>
