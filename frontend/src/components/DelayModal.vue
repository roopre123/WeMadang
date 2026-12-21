<!--
  DelayModal.vue — 딜레이 보정 모달 내용 (공통 프레임의 AppModal 안에 넣어 쓴다)
  기준: docs/design/screens/delay.md
  모달 열고 닫기, 측정 진행(카운트다운, 신호, 시간 재기), 저장, 토스트는 부모가 처리한다.
  이 컴포넌트는 props로 받은 단계를 그리고 emit만 보낸다.

  store:
    overlay               — 표출 URL(overlayUrl)과 [복사](copyUrl)를 직접 씀

  props:
    step: 'intro' | 'countdown' | 'waiting' | 'success' | 'fail' | 'result' — 지금 단계 (default: 'intro')
    round: number         — 회차 1 ~ 3 (default: 1)
    lastSeconds: number   — 방금 회차 결과. success 단계에서 씀 (default: 0)
    failReason: 'too-early' | 'timeout' — 실패 이유. fail 단계에서 씀 (default: 'too-early')
    values: number[]      — 3회 측정값. result 단계에서 씀 (default: [])
    result: number        — 평균(소수점 한 자리). result 단계에서 수정 가능 (default: 0)
    connected: boolean    — OBS 연결 여부. intro 안내에 점과 글자로 보여줌. 참고용이라 [측정]을 막지 않음 (default: false)
    signal: boolean       — 개발-03 임시 신호. waiting 단계에서 false면 회색 박스, true면 주황 박스 (default: false)
                            개발-43에서 신호를 표출 화면으로 옮기면 이 props와 신호 박스를 지운다

  emits:
    cancel                — [취소] 클릭
    start                 — [측정] 클릭
    seen                  — [보였어요] 클릭
    next                  — [다음하기] 클릭
    retry                 — [다시] 클릭
    update:result         — 결과 입력칸 수정 (숫자). 숫자가 아니면 보내지 않음
    save                  — [저장] 클릭 (입력이 올바를 때만)

  사용 예:
    <AppModal :open="open" @close="open = false">
      <DelayModal
        :step="step" :round="round" :last-seconds="last" :fail-reason="reason"
        :values="values" :result="result" :connected="connected" :signal="signal"
        @cancel="open = false" @start="..." @seen="..." @next="..." @retry="..."
        @update:result="result = $event" @save="..."
      />
    </AppModal>
-->
<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useOverlayStore } from '@/stores/overlay'

type Step = 'intro' | 'countdown' | 'waiting' | 'success' | 'fail' | 'result'

const props = withDefaults(defineProps<{
  step?: Step
  round?: number
  lastSeconds?: number
  failReason?: 'too-early' | 'timeout'
  values?: number[]
  result?: number
  connected?: boolean
  signal?: boolean
}>(), {
  step: 'intro',
  round: 1,
  lastSeconds: 0,
  failReason: 'too-early',
  values: () => [],
  result: 0,
  connected: false,
  signal: false,
})

const emit = defineEmits<{
  cancel: []
  start: []
  seen: []
  next: []
  retry: []
  'update:result': [value: number]
  save: []
}>()

const TOTAL_ROUNDS = 3
const MAX_SECONDS = 15

const overlay = useOverlayStore()

const roundTitle = computed(() => `딜레이 보정 ${props.round}/${TOTAL_ROUNDS}`)
const statusText = computed(() => (props.connected ? 'OBS 연결됨' : 'OBS 연결 안 됨'))

const fmt = (n: number) => n.toFixed(1)

// 결과 입력칸: 글자 그대로 들고 있다가 올바른지 따진다
const resultText = ref(fmt(props.result))

watch(() => props.result, (value) => {
  if (Number(resultText.value) !== value) resultText.value = fmt(value)
})

const resultError = computed(() => {
  const text = resultText.value.trim()
  if (text === '') return '숫자를 넣어주세요.'
  if (!/^\d+(\.\d*)?$/.test(text)) return '숫자만 넣어주세요.'
  if (/\.\d{2,}/.test(text)) return '소수 한 자리까지만 넣어주세요.'
  if (Number(text) > MAX_SECONDS) return `0부터 ${MAX_SECONDS} 사이로 넣어주세요.`
  return ''
})

function onResultInput() {
  const text = resultText.value.trim()
  if (text === '' || Number.isNaN(Number(text))) return
  emit('update:result', Number(text))
}

function onSave() {
  if (!resultError.value) emit('save')
}
</script>

<template>
  <div class="delay-modal">
    <!-- #1 안내 -->
    <template v-if="step === 'intro'">
      <h3 class="text-heading delay-title">딜레이 보정</h3>
      <p class="text-body delay-lead">OBS에 위마당 화면을 먼저 넣어주세요.</p>

      <div class="delay-url-row">
        <input
          class="input delay-url-input"
          type="text"
          readonly
          :value="overlay.overlayUrl"
          aria-label="표출 URL"
        />
        <button class="btn btn-secondary btn-sm" @click="overlay.copyUrl">복사</button>
      </div>

      <p class="text-small delay-status">
        <span class="delay-dot" :class="connected ? 'delay-dot-on' : 'delay-dot-off'" />
        <span>{{ statusText }}</span>
      </p>

      <div class="text-body delay-guide">
        <p>치지직에서 내 방송 화면을 같이 띄워주세요.</p>
        <p>방송에서 색이 바뀌는 순간 [보였어요]를 눌러주세요.</p>
        <p>3번 측정합니다.</p>
      </div>

      <div class="delay-actions">
        <button class="btn btn-secondary btn-md" @click="emit('cancel')">취소</button>
        <button class="btn btn-primary btn-md" @click="emit('start')">측정</button>
      </div>
    </template>

    <!-- #2 카운트다운 -->
    <template v-else-if="step === 'countdown'">
      <h3 class="text-heading delay-title">{{ roundTitle }}</h3>
      <p class="text-body delay-lead">방송 화면을 봐주세요.</p>
    </template>

    <!-- #3 대기, #4 신호 (모달은 같은 화면) -->
    <template v-else-if="step === 'waiting'">
      <h3 class="text-heading delay-title">{{ roundTitle }}</h3>
      <p class="text-body delay-lead">방송화면에서 주황색이 되면 아래 버튼을 클릭해주세요.</p>

      <!-- 개발-03 임시 신호. 개발-43에서 표출 화면으로 옮기면 이 박스를 지운다 -->
      <div class="delay-signal" :class="signal ? 'signal-on' : 'signal-wait'">
        {{ signal ? '지금!' : '곧 신호가 뜹니다.' }}
      </div>

      <div class="delay-actions delay-actions-center">
        <button class="btn btn-primary btn-md" @click="emit('seen')">보였어요</button>
      </div>
    </template>

    <!-- #5 성공 -->
    <template v-else-if="step === 'success'">
      <h3 class="text-heading delay-title delay-ok">
        {{ round }}/{{ TOTAL_ROUNDS }} 완료 ({{ fmt(lastSeconds) }}초)
      </h3>
      <div class="delay-actions delay-actions-center">
        <button class="btn btn-primary btn-md" @click="emit('next')">다음하기</button>
      </div>
    </template>

    <!-- #5 실패 -->
    <template v-else-if="step === 'fail'">
      <div class="delay-fail">
        <template v-if="failReason === 'too-early'">
          <p class="text-subheading">너무 빨라요, 다시할게요.</p>
        </template>
        <template v-else>
          <p class="text-subheading">15초 동안 신호가 안 왔어요.</p>
          <p class="text-body">OBS에 화면이 송출되고 있는지 확인해주세요.</p>
        </template>
      </div>
      <div class="delay-actions delay-actions-center">
        <button class="btn btn-primary btn-md" @click="emit('seen')">보였어요</button>
      </div>
    </template>

    <!-- #6 결과 -->
    <template v-else>
      <h3 class="text-heading delay-title delay-ok">딜레이 {{ fmt(result) }}초</h3>

      <ul class="delay-values text-body">
        <li v-for="(value, i) in values" :key="i">{{ fmt(value) }}</li>
      </ul>

      <div class="delay-result-row">
        <input
          v-model="resultText"
          class="input delay-result-input"
          :class="{ 'is-invalid': resultError }"
          type="text"
          inputmode="decimal"
          aria-label="딜레이 (초)"
          :aria-invalid="resultError ? 'true' : 'false'"
          @input="onResultInput"
        />
        <span class="text-body">초</span>
      </div>
      <p class="text-small delay-error" role="alert">{{ resultError }}</p>

      <div class="delay-actions delay-actions-center">
        <button class="btn btn-secondary btn-md" @click="emit('retry')">다시</button>
        <button class="btn btn-secondary btn-md" @click="emit('cancel')">취소</button>
        <button class="btn btn-primary btn-md" :disabled="!!resultError" @click="onSave">저장</button>
      </div>
    </template>
  </div>
</template>

<style scoped>
.delay-modal {
  text-align: center;
}

/* 제목은 AppModal의 X 버튼과 겹치지 않게 양옆을 같이 비운다 */
.delay-title {
  margin-bottom: var(--space-2);
  padding: 0 var(--space-5);
}

.delay-lead {
  margin-bottom: var(--space-4);
}

.delay-ok {
  color: var(--color-accent);
}

.delay-url-row {
  display: flex;
  gap: var(--space-2);
  margin-bottom: var(--space-2);
}

.delay-url-input {
  flex: 1;
  min-width: 0;
  border-style: dotted;
  text-overflow: ellipsis;
}

.delay-status {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-2);
  margin-bottom: var(--space-3);
}

.delay-dot {
  width: 8px;
  height: 8px;
  flex-shrink: 0;
  border-radius: 50%;
}

.delay-dot-on {
  background: var(--color-success);
}

.delay-dot-off {
  background: var(--color-error);
}

.delay-guide {
  margin-bottom: var(--space-4);
}

.delay-guide p + p {
  margin-top: var(--space-1);
}

.delay-actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-2);
}

.delay-actions-center {
  justify-content: center;
}

/* 개발-03 임시 신호 박스. 개발-43에서 지움 */
.delay-signal {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 96px;
  margin-bottom: var(--space-4);
  border-radius: var(--radius-btn);
  font-size: var(--font-size-subheading);
  font-weight: var(--font-weight-bold);
  line-height: var(--line-height-heading);
  color: var(--color-on-signal);
}

.signal-wait {
  background: var(--color-signal-wait);
}

.signal-on {
  background: var(--color-signal-on);
}

.delay-fail {
  margin-bottom: var(--space-4);
  color: var(--color-error);
}

.delay-values {
  display: flex;
  justify-content: center;
  gap: var(--space-4);
  margin-bottom: var(--space-3);
  list-style: none;
  font-weight: var(--font-weight-bold);
}

.delay-result-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-2);
}

.delay-result-input {
  width: 96px;
  text-align: center;
  border-style: dotted;
}

.delay-result-input.is-invalid {
  border-color: var(--color-error);
}

/* 안내 자리는 늘 비워둬서 문구가 생겨도 버튼이 밀리지 않게 한다 */
.delay-error {
  min-height: calc(var(--font-size-small) * var(--line-height-body));
  margin: var(--space-1) 0 var(--space-3);
  color: var(--color-error);
}
</style>
