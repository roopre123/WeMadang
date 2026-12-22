<!--
  DelayOverlay.vue — 송출 화면 조각: 딜레이 측정 중 (표출 화면, 1920×1080 고정)
  screens/delay.md 오른쪽 열(표출 화면). 표출 페이지가 딜레이 측정 중일 때 보여준다.
  props를 받아 그리기만 한다 (타이머 없음). 버튼, 마우스 올림 효과 없음 (보여주기만)

  props:
    phase: 'countdown' | 'waiting' | 'signal' | 'result' — 지금 단계
    count: number     — 카운트다운 숫자 (3, 2, 1). countdown일 때 (default: 3)
    values: number[]  — 결과 단계의 3회 측정값 (default: [])
    result: number    — 결과 단계의 평균 (default: 0)

  emits: 없음
-->
<script setup lang="ts">
withDefaults(defineProps<{
  phase: 'countdown' | 'waiting' | 'signal' | 'result'
  count?: number
  values?: number[]
  result?: number
}>(), {
  count: 3,
  values: () => [],
  result: 0,
})
</script>

<template>
  <div class="overlay-screen delay-overlay">
    <div v-if="phase === 'countdown'" class="delay-body">
      <div class="delay-count">{{ count }}</div>
      <div class="delay-label">딜레이 측정 중</div>
    </div>

    <div v-else-if="phase === 'waiting' || phase === 'signal'" class="delay-body">
      <!-- 대기와 신호는 같은 박스 (색과 글자만 바뀜) -->
      <div class="delay-box" :class="phase === 'signal' ? 'delay-box-on' : 'delay-box-wait'">
        {{ phase === 'signal' ? '지금!' : '곧 신호가 뜹니다.' }}
      </div>
      <div class="delay-label">딜레이 측정 중</div>
    </div>

    <div v-else class="delay-body">
      <div class="delay-result">딜레이 {{ result.toFixed(1) }}초</div>
      <div class="delay-values">
        <span v-for="(v, i) in values" :key="i">{{ v.toFixed(1) }}</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.delay-overlay {
  display: flex;
  align-items: center;
  justify-content: center;
}

.delay-body {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-5);
  text-align: center;
}

/* 카운트다운 숫자: 표출 큰 제목(72px)의 4배 */
.delay-count {
  font-size: calc(var(--font-size-overlay-hero) * 4);
  font-weight: var(--font-weight-bold);
  line-height: var(--line-height-heading);
}

.delay-label {
  font-size: var(--font-size-overlay-sub);
  color: var(--color-text-sub);
}

/* 대기 / 신호 박스: 같은 크기, 같은 자리 */
.delay-box {
  display: flex;
  align-items: center;
  justify-content: center;
  width: var(--container-width);
  height: calc(var(--overlay-tile-height) * 3);
  border-radius: var(--radius-card);
  font-size: var(--font-size-overlay-hero);
  font-weight: var(--font-weight-bold);
}

.delay-box-wait {
  background: var(--color-signal-wait);
  color: var(--color-text);
}

.delay-box-on {
  background: var(--color-signal-on);
  color: var(--color-on-signal);
}

.delay-result {
  font-size: var(--font-size-overlay-hero);
  font-weight: var(--font-weight-bold);
  line-height: var(--line-height-heading);
  color: var(--color-accent);
}

.delay-values {
  display: flex;
  gap: var(--space-6);
  font-size: var(--font-size-overlay-title);
  font-weight: var(--font-weight-bold);
}
</style>
