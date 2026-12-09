<!--
  OverlayIdlePreview.vue — 송출 화면(빈 배경) 미리보기
  접속: /preview/overlay-idle

  확인 항목:
    - 1920×1080 그대로 / 0.3배(576×324)로 줄인 것
    - 라이트 / 다크 (OS 설정과 별개로 강제 전환)
    - 빈 배경 / 없는 주소 (왼쪽 아래 안내가 바뀜). 로고·아래 안내 위치가 게임 목록 화면과 같은지
-->
<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import OverlayIdle from '@/components/overlay/OverlayIdle.vue'
import OverlayPreviewBox from '@/components/overlay/OverlayPreviewBox.vue'

const size = ref<'both' | 'full' | 'small'>('both')
const theme = ref<'light' | 'dark'>('light')
const invalid = ref<'off' | 'on'>('off')

const sizes = [['both', '둘 다'], ['full', '1920×1080'], ['small', '0.3배 (576×324)']] as const
const themes = [['light', '라이트'], ['dark', '다크']] as const
const invalids = [['off', '빈 배경'], ['on', '없는 주소']] as const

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
          v-for="[v, label] in invalids" :key="v"
          class="btn btn-sm" :class="invalid === v ? 'btn-primary' : 'btn-secondary'"
          @click="invalid = v"
        >{{ label }}</button>
      </div>
    </div>

    <div class="preview-stage">
      <section v-if="size !== 'small'" class="preview-block">
        <h2 class="text-subheading">1920×1080</h2>
        <div class="preview-full">
          <OverlayIdle :invalid-key="invalid === 'on'" />
        </div>
      </section>

      <section v-if="size !== 'full'" class="preview-block">
        <h2 class="text-subheading">0.3배 (576×324)</h2>
        <div class="preview-small">
          <OverlayPreviewBox>
            <OverlayIdle :invalid-key="invalid === 'on'" />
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
