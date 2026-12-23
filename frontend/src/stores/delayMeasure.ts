import { defineStore } from 'pinia'
import { ref } from 'vue'
import { useDelayStore } from '@/stores/delay'
import { useToastStore } from '@/stores/toast'
import { useControlSocketStore } from '@/stores/controlSocket'
import type { DelayMessage } from '@/types/overlay'

type Step = 'intro' | 'countdown' | 'waiting' | 'success' | 'fail' | 'result'
type FailReason = 'too-early' | 'timeout' | 'error' // error: 서버에서 시간을 못 받음

const COUNTDOWN_MS = 3000 // 카운트다운 3초
const WAIT_MIN_MS = 2000 // 신호 전 무작위 대기 최소
const WAIT_MAX_MS = 4000 // 신호 전 무작위 대기 최대
const ANSWER_MS = 3000 // 서버 답을 기다리는 최대 시간
const MIN_SECONDS = 0.3 // 이보다 빠르면 너무 빠름
const MAX_SECONDS = 15 // 이보다 늦으면 시간 초과
const ROUNDS = 3 // 측정 횟수

// 딜레이 보정 모달 진행 상태 (열림, 단계, 측정값)
export const useDelayMeasureStore = defineStore('delayMeasure', () => {
  const open = ref(false) // 모달 열림
  const step = ref<Step>('intro') // 지금 단계
  const round = ref(1) // 회차 1 ~ 3
  const lastSeconds = ref(0) // 방금 회차 결과
  const failReason = ref<FailReason>('too-early') // 실패 이유
  const values = ref<number[]>([]) // 성공한 측정값
  const result = ref(0) // 평균 (직접 수정 가능)
  const saving = ref(false) // 저장 요청 중

  let timer: ReturnType<typeof setTimeout> | undefined // 지금 걸린 예약 하나
  let signalSent = false // 이번 회차 신호를 보냈는지
  let waitingAnswer = false // 서버 답을 기다리는 중인지

  // 송출 화면에 지금 단계 알리기
  function notify(type: DelayMessage['type']) {
    useControlSocketStore().sendDelay(type)
  }

  // 송출 화면에 결과 알리기 (3회 값, 결과)
  function notifyResult() {
    useControlSocketStore().sendDelay('DELAY_RESULT', [...values.value], result.value)
  }

  // 이번 회차의 예약과 표시 지우기
  function clearRound() {
    clearTimeout(timer)
    signalSent = false
    waitingAnswer = false
  }

  // 헤더 [딜레이 보정]
  function openModal() {
    reset()
    open.value = true
  }

  // [취소], X, 뒤 배경, 로그아웃, 저장 성공
  function close() {
    if (open.value) notify('DELAY_END') // 송출 화면을 원래 화면으로
    reset()
    open.value = false
  }

  // 처음 상태로
  function reset() {
    clearRound()
    step.value = 'intro'
    round.value = 1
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
    clearRound()
    step.value = 'countdown'
    notify('DELAY_COUNTDOWN') // 송출 화면 3 → 2 → 1
    timer = setTimeout(() => {
      step.value = 'waiting'
      notify('DELAY_WAITING') // 송출 화면 회색 박스
      const wait = WAIT_MIN_MS + Math.random() * (WAIT_MAX_MS - WAIT_MIN_MS)
      timer = setTimeout(sendSignal, wait)
    }, COUNTDOWN_MS)
  }

  // 신호 보내기 (서버가 이 순간부터 시간을 잼), 15초 제한 예약
  function sendSignal() {
    signalSent = true
    notify('DELAY_SIGNAL') // 송출 화면 주황 "지금!"
    timer = setTimeout(() => fail('timeout'), MAX_SECONDS * 1000)
  }

  // [보였어요]: 서버에 걸린 시간을 물어봄
  function seen() {
    // 실패 화면의 [보였어요] = 같은 회차 다시
    if (step.value === 'fail') {
      beginRound()
      return
    }
    // 답을 기다리는 중에 또 누르면 무시
    if (step.value !== 'waiting' || waitingAnswer) return

    // 신호 전에 누름
    if (!signalSent) {
      fail('too-early')
      return
    }

    clearTimeout(timer) // 15초 제한 멈춤
    waitingAnswer = true
    timer = setTimeout(() => fail('error'), ANSWER_MS) // 답이 안 오면 실패

    const sent = useControlSocketStore().sendDelaySeen(receiveSecond)
    if (!sent) fail('error') // 연결이 끊겨 있음
  }

  // 서버가 잰 시간으로 판정
  function receiveSecond(second: number | null) {
    if (!waitingAnswer) return // 그 사이 닫았거나 이미 실패 처리됨

    if (second === null) {
      fail('error')
      return
    }
    if (second < MIN_SECONDS) {
      fail('too-early')
      return
    }
    if (second > MAX_SECONDS) {
      fail('timeout')
      return
    }

    clearRound()
    lastSeconds.value = Math.round(second * 10) / 10 // 판정한 다음 소수 한 자리로
    values.value.push(lastSeconds.value)
    step.value = 'success'
    notify('DELAY_WAITING') // 송출 화면 회색 박스 (다음 회차 기다림)
  }

  // 실패 화면으로
  function fail(reason: FailReason) {
    clearRound()
    failReason.value = reason
    step.value = 'fail'
    notify('DELAY_WAITING') // 송출 화면 회색 박스 (같은 회차 다시 기다림)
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
    notifyResult() // 송출 화면에 결과
  }

  // [다시]: 처음부터 다시 3회
  function retry() {
    start()
  }

  // 결과 입력칸 수정 (DelayModal이 숫자일 때만 보냄)
  function updateResult(value: number) {
    result.value = value
    // 방송 숫자도 맞춤. 0~15 밖이면 서버가 버리니 안 보냄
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
