<!--
  DelayPreview.vue — 딜레이 보정 모달 미리보기
  접속: /preview/delay

  확인 항목:
    - 모든 단계 한 화면: 안내, 카운트다운, 대기(signal 꺼짐), 신호(signal 켜짐), 성공, 실패(too-early / timeout), 결과(정상 / 입력 오류)
    - 너비 1920 / 1024 (iframe 안에서 실제 미디어 쿼리가 적용됨)
    - 라이트 / 다크 (OS 설정과 별개로 강제 전환) — 대기·신호 박스, 오류 입력칸 색
    - OBS 연결: 안 됨 / 됨 → #1의 점과 글자
    - 깨지기 쉬운 경우: 긴 표출 URL, 0.3초 / 14.9초 측정값
-->
<script setup lang="ts">
import { computed, ref } from 'vue'

const width = ref(1920)
const height = ref(1400)
const theme = ref<'light' | 'dark'>('light')
const connected = ref<'off' | 'on'>('off')

const src = computed(
  () => `/preview/delay-frame?connected=${connected.value}&theme=${theme.value}`,
)

const widths = [1920, 1024]
const themes = [['light', '라이트'], ['dark', '다크']] as const
const connecteds = [['off', 'OBS 연결 안 됨'], ['on', 'OBS 연결됨']] as const
</script>

<template>
  <div class="delay-preview">
    <div class="preview-controls">
      <div class="preset-buttons">
        <button
          v-for="w in widths" :key="w"
          class="btn btn-sm" :class="width === w ? 'btn-primary' : 'btn-secondary'"
          @click="width = w"
        >{{ w }}</button>
      </div>
      <div class="preset-buttons">
        <button
          v-for="[v, label] in themes" :key="v"
          class="btn btn-sm" :class="theme === v ? 'btn-primary' : 'btn-secondary'"
          @click="theme = v"
        >{{ label }}</button>
      </div>
      <div class="preset-buttons">
        <button
          v-for="[v, label] in connecteds" :key="v"
          class="btn btn-sm" :class="connected === v ? 'btn-primary' : 'btn-secondary'"
          @click="connected = v"
        >{{ label }}</button>
      </div>
    </div>

    <div class="preview-stage">
      <iframe :key="src" class="preview-frame" :src="src" :width="width" :height="height" title="딜레이 보정 모달 미리보기" />
    </div>
  </div>
</template>

<style scoped>
.delay-preview {
  padding: var(--space-3);
}

.preview-controls {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-4);
  margin-bottom: var(--space-3);
}

.preset-buttons {
  display: flex;
  gap: var(--space-2);
}

.preview-stage {
  overflow-x: auto;
}

.preview-frame {
  display: block;
  border: 1px solid var(--color-border);
  background: var(--color-background);
}
</style>
