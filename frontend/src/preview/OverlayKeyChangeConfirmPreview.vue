<!--
  OverlayKeyChangeConfirmPreview.vue — 방송 화면 주소 변경 확인 모달 미리보기
  접속: /preview/overlay-key-change-confirm

  확인 항목:
    - 너비 1920 / 1024 (iframe 안에서 실제 미디어 쿼리가 적용됨)
    - 라이트 / 다크 (OS 설정과 별개로 강제 전환) — 특히 [변경하기]의 error 색
    - 보내는 중: 끄기 / 켜기 → 두 버튼 모두 비활성
-->
<script setup lang="ts">
import { computed, ref } from 'vue'

const width = ref(1920)
const height = ref(900)
const theme = ref<'light' | 'dark'>('light')
const submitting = ref<'off' | 'on'>('off')

const src = computed(
  () => `/preview/overlay-key-change-confirm-frame?submitting=${submitting.value}&theme=${theme.value}`,
)

const widths = [1920, 1024]
const themes = [['light', '라이트'], ['dark', '다크']] as const
const submittings = [['off', '보내는 중 아님'], ['on', '보내는 중']] as const
</script>

<template>
  <div class="key-change-preview">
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
          v-for="[v, label] in submittings" :key="v"
          class="btn btn-sm" :class="submitting === v ? 'btn-primary' : 'btn-secondary'"
          @click="submitting = v"
        >{{ label }}</button>
      </div>
    </div>

    <div class="preview-stage">
      <iframe :key="src" class="preview-frame" :src="src" :width="width" :height="height" title="주소 변경 확인 모달 미리보기" />
    </div>
  </div>
</template>

<style scoped>
.key-change-preview {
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
