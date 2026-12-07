<!--
  LegalPreview.vue — 이용약관·개인정보 처리방침 화면 미리보기
  접속: /preview/legal

  확인 항목:
    - 탭 이용약관 / 개인정보 처리방침 (프레임 안의 탭으로 바꿀 수 있음. 푸터 링크는 새 탭으로 열림)
    - 너비 1920 / 1024 (iframe 안에서 실제 미디어 쿼리가 적용됨)
    - 라이트 / 다크 (OS 설정과 별개로 강제 전환)
    - 1024 너비에서 표가 800 밖으로 넘치지 않는지 (긴 주소가 든 칸), ol 안의 ul 들여쓰기
-->
<script setup lang="ts">
import { computed, ref } from 'vue'

const width = ref(1920)
const height = ref(1000)
const theme = ref<'light' | 'dark'>('light')
const doc = ref<'terms' | 'privacy'>('terms')

const src = computed(() => `/preview/legal-frame?doc=${doc.value}&theme=${theme.value}`)

const widths = [1920, 1024]
const themes = [['light', '라이트'], ['dark', '다크']] as const
const docs = [['terms', '이용약관'], ['privacy', '개인정보 처리방침']] as const
</script>

<template>
  <div class="legal-preview">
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
          v-for="[v, label] in docs" :key="v"
          class="btn btn-sm" :class="doc === v ? 'btn-primary' : 'btn-secondary'"
          @click="doc = v"
        >{{ label }}</button>
      </div>
    </div>

    <div class="preview-stage">
      <iframe :key="src" class="preview-frame" :src="src" :width="width" :height="height" title="약관 화면 미리보기" />
    </div>
  </div>
</template>

<style scoped>
.legal-preview {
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
