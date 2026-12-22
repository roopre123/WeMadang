<!--
  DelayOverlayPreview.vue — 송출 화면 조각(딜레이 측정 중) 미리보기
  접속: /preview/delay-overlay

  확인 항목:
    - 1920×1080 그대로 / 0.3배(576×324)로 줄인 것
    - 라이트 / 다크 (OS 설정과 별개로 강제 전환)
    - 네 단계: 카운트다운 3 / 대기 / 신호 / 결과. 대기와 신호의 박스 크기·자리가 같은지
-->
<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import DelayOverlay from '@/components/overlay/DelayOverlay.vue'
import OverlayPreviewBox from '@/components/overlay/OverlayPreviewBox.vue'

const size = ref<'both' | 'full' | 'small'>('both')
const theme = ref<'light' | 'dark'>('light')
const phase = ref<'countdown' | 'waiting' | 'signal' | 'result'>('countdown')

const sizes = [['both', '둘 다'], ['full', '1920×1080'], ['small', '0.3배 (576×324)']] as const
const themes = [['light', '라이트'], ['dark', '다크']] as const
const phases = [['countdown', '카운트다운 3'], ['waiting', '대기'], ['signal', '신호'], ['result', '결과']] as const
const values = [3.1, 3.3, 3.2]

function applyTheme() {
  document.documentElement.dataset.theme = theme.value
}
onMounted(applyTheme)
watch(theme, applyTheme)
</script>

<template>
  <div class="overlay-preview">
    <div class="preview-controls">
      <div class="preset-buttons">
        <button
          v-for="[v, label] in sizes" :key="v"
          class="btn btn-sm" :class="size === v ? 'btn-primary' : 'btn-secondary'"
          @click="size = v"
        >{{ label }}</button>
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
          v-for="[v, label] in phases" :key="v"
          class="btn btn-sm" :class="phase === v ? 'btn-primary' : 'btn-secondary'"
          @click="phase = v"
        >{{ label }}</button>
      </div>
    </div>

    <div class="preview-stage">
      <section v-if="size !== 'small'" class="preview-block">
        <h2 class="text-subheading">1920×1080</h2>
        <div class="preview-full">
          <DelayOverlay :phase="phase" :count="3" :values="values" :result="3.2" />
        </div>
      </section>

      <section v-if="size !== 'full'" class="preview-block">
        <h2 class="text-subheading">0.3배 (576×324)</h2>
        <div class="preview-small">
          <OverlayPreviewBox>
            <DelayOverlay :phase="phase" :count="3" :values="values" :result="3.2" />
          </OverlayPreviewBox>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.overlay-preview {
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
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
  overflow-x: auto;
}

.preview-block {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.preview-full {
  width: var(--overlay-width);
  border: 1px solid var(--color-border);
}

.preview-small {
  width: var(--preview-width);
  border: 1px solid var(--color-border);
}
</style>
