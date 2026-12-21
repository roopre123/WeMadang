<!--
  DelayFramePreview.vue — 딜레이 보정 모달 미리보기용 내부 페이지 (DelayPreview의 iframe 안에서 열림)
  접속: /preview/delay-frame?theme=light|dark&connected=on|off
  모든 단계를 한 화면에 모달 모양(AppModal과 같은 크기, 배경, 그림자)으로 늘어놓는다. 진짜 AppModal은 겹치므로 쓰지 않는다 (route meta noFrame).
-->
<script setup lang="ts">
import { onMounted } from 'vue'
import { useRoute } from 'vue-router'
import DelayModal from '@/components/DelayModal.vue'
import { useOverlayStore } from '@/stores/overlay'

const query = useRoute().query
const connected = query.connected === 'on'

// 표출 URL이 길 때를 보려고 긴 주소를 넣어둔다
useOverlayStore().overlayUrl =
  'https://wemadang.example.com/overlay/9f8b6c1e-2d4a-4e7b-a3c5-0123456789abcdef0123456789abcdef'

onMounted(() => {
  const theme = query.theme
  if (theme === 'light' || theme === 'dark') {
    document.documentElement.dataset.theme = theme
  }
})

const samples = [
  { label: '#1 안내', props: { step: 'intro' } },
  { label: '#2 카운트다운', props: { step: 'countdown', round: 1 } },
  { label: '#3 대기 (signal=false)', props: { step: 'waiting', round: 1, signal: false } },
  { label: '#4 신호 (signal=true)', props: { step: 'waiting', round: 1, signal: true } },
  { label: '#5 성공', props: { step: 'success', round: 1, lastSeconds: 3.2 } },
  { label: '#5 성공 (0.3초, 짧음)', props: { step: 'success', round: 2, lastSeconds: 0.3 } },
  { label: '#5 성공 (14.9초, 김)', props: { step: 'success', round: 3, lastSeconds: 14.9 } },
  { label: '#5 실패 too-early', props: { step: 'fail', round: 1, failReason: 'too-early' } },
  { label: '#5 실패 timeout', props: { step: 'fail', round: 1, failReason: 'timeout' } },
  { label: '#6 결과 (정상)', props: { step: 'result', values: [3.1, 3.3, 3.2], result: 3.2 } },
  { label: '#6 결과 (값이 작거나 큼)', props: { step: 'result', values: [0.3, 14.9, 7.6], result: 7.6 } },
  { label: '#6 결과 (입력 오류: 범위 밖)', props: { step: 'result', values: [3.1, 3.3, 3.2], result: 16 } },
  { label: '#6 결과 (입력 오류: 소수 둘째 자리)', props: { step: 'result', values: [3.1, 3.3, 3.2], result: 3.25 } },
] as const
</script>

<template>
  <div class="delay-samples">
    <section v-for="s in samples" :key="s.label" class="delay-sample">
      <p class="text-small delay-sample-label">{{ s.label }}</p>
      <div class="delay-sample-box">
        <DelayModal v-bind="s.props" :connected="connected" />
      </div>
    </section>
  </div>
</template>

<style scoped>
.delay-samples {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(520px, 1fr));
  gap: var(--space-4);
  padding: var(--space-4);
  background: var(--color-surface);
  min-height: 100vh;
}

.delay-sample-label {
  margin-bottom: var(--space-2);
  color: var(--color-text-sub);
}

/* AppModal의 .modal-box 와 같은 모양 */
.delay-sample-box {
  max-width: 520px;
  padding: var(--space-5);
  background: var(--color-background);
  border-radius: var(--radius-card);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.18);
}

@media (max-width: 1279px) {
  .delay-samples {
    grid-template-columns: 1fr;
  }
}
</style>
