import { defineStore } from 'pinia'
import { ref } from 'vue'
import { useDelayStore } from '@/stores/delay'
import { useToastStore } from '@/stores/toast'
import { useControlSocketStore } from '@/stores/controlSocket'
import type { DelayMessage } from '@/types/overlay'

type Step = 'intro' | 'countdown' | 'waiting' | 'success' | 'fail' | 'result'
type FailReason = 'too-early' | 'timeout'

const COUNTDOWN_MS = 3000 // 카운트다운 3초
const WAIT_MIN_MS = 2000 // 신호 전 무작위 대기 최소
const WAIT_MAX_MS = 4000 // 신호 전 무작위 대기 최대
const MIN_SECONDS = 0.3 // 이보다 빠르면 너무 빠름
const MAX_SECONDS = 15 // 이보다 늦으면 시간 초과
const ROUNDS = 3 // 측정 횟수

// 딜레이 보정 모달 진행 상태 (열림, 단계, 측정값)
export const useDelayMeasureStore = defineStore('delayMeasure', () => {
  const open = ref(false) // 모달 열림
  const step = ref<Step>('intro') // 지금 단계
  const round = ref(1) // 회차 1 ~ 3
  const signal = ref(false) // 임시 신호 켜짐 (5번에서 지움)
  const lastSeconds = ref(0) // 방금 회차 결과
  const failReason = ref<FailReason>('too-early') // 실패 이유
  const values = ref<number[]>([]) // 성공한 측정값
  const result = ref(0) // 평균 (직접 수정 가능)
  const saving = ref(false) // 저장 요청 중

  let timer: ReturnType<typeof setTimeout> | undefined // 지금 걸린 예약 하나
  let signalAt = 0 // 신호가 뜬 시각 (performance.now, 5번에서 서버 시각으로)

  // [개발-43] 송출 화면에 지금 단계 알리기
  function notify(type: DelayMessage['type']) {
    useControlSocketStore().sendDelay(type)
  }

  // [개발-43] 송출 화면에 결과 알리기 (3회 값, 결과)
  function notifyResult() {
    useControlSocketStore().sendDelay('DELAY_RESULT', [...values.value], result.value)
  }

  // 헤더 [딜레이 보정]
  function openModal() {
    reset()
    open.value = true
  }

  // [취소], X, 뒤 배경, 로그아웃, 저장 성공
  function close() {
    if (open.value) notify('DELAY_END') // [개발-43] 송출 화면을 원래 화면으로
    reset()
    open.value = false
  }

  // 예약 지우고 처음 상태로
  function reset() {
    clearTimeout(timer)
    step.value = 'intro'
    round.value = 1
    signal.value = false
    values.value = []
    result.value = 0
  }

  // [측정]
  function start() {
    round.value = 1
    values.value = []
    beginRound()
  }

  // 한 회차 시작: 카운트다운 → 대기 → 무작위 시간 뒤 신호
  function beginRound() {
    clearTimeout(timer)
    signal.value = false
    step.value = 'countdown'
    notify('DELAY_COUNTDOWN') // [개발-43] 송출 화면 3 → 2 → 1
    timer = setTimeout(() => {
      step.value = 'waiting'
      notify('DELAY_WAITING') // [개발-43] 송출 화면 회색 박스
      const wait = WAIT_MIN_MS + Math.random() * (WAIT_MAX_MS - WAIT_MIN_MS)
      timer = setTimeout(showSignal, wait)
    }, COUNTDOWN_MS)
  }

  // 신호 켜고 시각 기록, 15초 제한 예약
  function showSignal() {
    signal.value = true
    signalAt = performance.now()
    notify('DELAY_SIGNAL') // [개발-43] 송출 화면 주황 "지금!"
    timer = setTimeout(() => fail('timeout'), MAX_SECONDS * 1000)
  }

  // [보였어요]
  function seen() {
    // 실패 화면의 [보였어요] = 같은 회차 다시
    if (step.value === 'fail') {
      beginRound()
      return
    }
    if (step.value !== 'waiting') return

    // 신호 전에 누름
    if (!signal.value) {
      fail('too-early')
      return
    }

    const seconds = (performance.now() - signalAt) / 1000
    if (seconds < MIN_SECONDS) {
      fail('too-early')
      return
    }
    // 탭이 뒤에 있어서 제한 예약이 늦게 실행된 경우
    if (seconds > MAX_SECONDS) {
      fail('timeout')
      return
    }

    clearTimeout(timer)
    signal.value = false
    lastSeconds.value = Math.round(seconds * 10) / 10 // 소수 한 자리
    values.value.push(lastSeconds.value)
    step.value = 'success'
    notify('DELAY_WAITING') // [개발-43] 송출 화면 회색 박스 (다음 회차 기다림)
  }

  // 실패 화면으로
  function fail(reason: FailReason) {
    clearTimeout(timer)
    signal.value = false
    failReason.value = reason
    step.value = 'fail'
    notify('DELAY_WAITING') // [개발-43] 송출 화면 회색 박스 (같은 회차 다시 기다림)
  }

  // [다음하기]: 3회 다 했으면 결과, 아니면 다음 회차
  function next() {
    if (values.value.length >= ROUNDS) {
      showResult()
      return
    }
    round.value++
    beginRound()
  }

  // 결과 화면: 평균 소수 한 자리
  function showResult() {
    const sum = values.value.reduce((a, b) => a + b, 0)
    result.value = Math.round((sum / values.value.length) * 10) / 10
    step.value = 'result'
    notifyResult() // [개발-43] 송출 화면에 결과
  }

  // [다시]: 처음부터 다시 3회
  function retry() {
    start()
  }

  // 결과 입력칸 수정 (DelayModal이 숫자일 때만 보냄)
  function updateResult(value: number) {
    result.value = value
    // [개발-43] 방송 숫자도 맞춤. 0~15 밖이면 서버가 버리니 안 보냄
    if (value >= 0 && value <= MAX_SECONDS) notifyResult()
  }

  // [저장]: 서버에 저장 → 토스트 → 닫기. 실패하면 모달 그대로
  async function save() {
    if (saving.value) return
    saving.value = true
    const delay = useDelayStore()
    const toast = useToastStore()

    const ok = await delay.saveDelay(result.value)
    saving.value = false

    if (!ok) {
      toast.show('딜레이를 저장하지 못했어요', 'error')
      return
    }
    toast.show(`딜레이 ${result.value.toFixed(1)}초로 저장했어요`, 'success')
    close()
  }

  return {
    open,
    step,
    round,
    signal,
    lastSeconds,
    failReason,
    values,
    result,
    openModal,
    close,
    start,
    seen,
    next,
    retry,
    updateResult,
    save,
  }
})
