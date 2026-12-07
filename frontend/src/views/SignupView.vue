<!--
  SignupView.vue — 가입 동의 화면 (조작 화면)
  기준: docs/design/screens/signup.md, docs/design/screens/common-frame.md (헤더는 로그인 전 모양)
  헤더/푸터는 공통 프레임이 그린다. 방송 패널 없음.

  props:
    submitting: boolean    — 동의 요청을 보내는 중 (default: false). true면 두 버튼 모두 비활성

  emits:
    cancel                 — [취소] 클릭
    agree                  — [동의하고 시작하기] 클릭 (세 체크가 모두 됐을 때만)

  체크 상태는 이 화면 안에서만 관리한다. 서버 요청과 이동은 부모가 처리한다.
  [보기]는 emit 없이 /terms, /privacy 를 새 탭으로 연다.
-->
<script setup lang="ts">
import { computed, ref } from 'vue'
import { IconCheck, IconExternalLink, IconLock, IconUserOff } from '@tabler/icons-vue'

withDefaults(defineProps<{
  submitting?: boolean
}>(), {
  submitting: false,
})

const emit = defineEmits<{
  cancel: []
  agree: []
}>()

const termsChecked = ref(false)
const privacyChecked = ref(false)
const ageChecked = ref(false)
const allChecked = computed(() => termsChecked.value && privacyChecked.value && ageChecked.value)

function onAgree() {
  if (allChecked.value) emit('agree')
}
</script>

<template>
  <section class="signup-view">
    <div class="signup-box">
      <h1 class="text-heading">위마당 가입</h1>
      <p class="text-body signup-desc">치지직 계정으로 가입해요. 따로 입력할 정보는 없어요.</p>

      <ul class="signup-notice">
        <li class="signup-notice-line">
          <IconLock size="16" stroke="2" />
          <span>채널 ID는 알아볼 수 없는 값으로 바꿔 저장해요.</span>
        </li>
        <li class="signup-notice-line">
          <IconUserOff size="16" stroke="2" />
          <span>닉네임은 저장하지 않고, 로그인할 때만 써요.</span>
        </li>
      </ul>

      <ul class="consent-list">
        <li class="consent-row">
          <label class="consent-label">
            <input v-model="termsChecked" class="consent-input" type="checkbox" />
            <span class="consent-box"><IconCheck class="consent-check" size="14" stroke="2" /></span>
            <span class="consent-text">이용약관에 동의합니다</span>
            <span class="consent-required">(필수)</span>
          </label>
          <a class="consent-link" href="/terms" target="_blank" rel="noopener">
            보기<IconExternalLink size="14" stroke="2" />
          </a>
        </li>
        <li class="consent-row">
          <label class="consent-label">
            <input v-model="privacyChecked" class="consent-input" type="checkbox" />
            <span class="consent-box"><IconCheck class="consent-check" size="14" stroke="2" /></span>
            <span class="consent-text">개인정보 처리방침에 동의합니다</span>
            <span class="consent-required">(필수)</span>
          </label>
          <a class="consent-link" href="/privacy" target="_blank" rel="noopener">
            보기<IconExternalLink size="14" stroke="2" />
          </a>
        </li>
        <li class="consent-row">
          <label class="consent-label">
            <input v-model="ageChecked" class="consent-input" type="checkbox" />
            <span class="consent-box"><IconCheck class="consent-check" size="14" stroke="2" /></span>
            <span class="consent-text">만 14세 이상입니다</span>
            <span class="consent-required">(필수)</span>
          </label>
        </li>
      </ul>

      <div class="signup-actions">
        <button class="btn btn-secondary btn-md" type="button" :disabled="submitting" @click="emit('cancel')">취소</button>
        <button class="btn btn-primary btn-md" type="button" :disabled="!allChecked || submitting" @click="onAgree">동의하고 시작하기</button>
      </div>
    </div>
  </section>
</template>

<style scoped>
/* 위 여백 64 (헤더 아래부터), 아래 여백 64 (푸터 위까지). 내용 묶음 폭 440을 가로 가운데 */
.signup-view {
  padding: var(--space-7) var(--space-4);
}

.signup-box {
  width: 100%;
  max-width: var(--signup-width);
  margin: 0 auto;
  text-align: left;
  color: var(--color-text);
}

.signup-desc {
  margin-top: var(--space-2);
  color: var(--color-text-sub);
}

/* 안내 상자 */
.signup-notice {
  display: flex;
  flex-direction: column;
  gap: var(--space-1);
  margin-top: var(--space-4);
  padding: var(--space-3);
  list-style: none;
  background: var(--color-surface);
  border-radius: var(--radius-btn);
}

.signup-notice-line {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  font-size: var(--font-size-small);
  line-height: var(--line-height-body);
  color: var(--color-text-sub);
}

.signup-notice-line svg {
  flex-shrink: 0;
}

/* 동의 목록: 각 줄 위에 구분선, 마지막 줄은 아래에도 */
.consent-list {
  margin-top: var(--space-4);
  padding: 0;
  list-style: none;
}

.consent-row {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-panel) 0;
  border-top: 1px solid var(--color-border);
}

.consent-row:last-child {
  border-bottom: 1px solid var(--color-border);
}

/* 체크박스나 동의 글자를 눌러도 체크가 바뀐다 */
.consent-label {
  display: flex;
  flex: 1;
  align-items: center;
  gap: var(--space-2);
  min-width: 0;
  cursor: pointer;
}

.consent-input {
  position: absolute;
  width: 1px;
  height: 1px;
  margin: -1px;
  overflow: hidden;
  clip-path: inset(50%);
  white-space: nowrap;
}

.consent-box {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: var(--checkbox-size);
  height: var(--checkbox-size);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-checkbox);
  background: transparent;
  color: var(--color-on-primary);
}

.consent-check {
  display: none;
}

.consent-input:checked + .consent-box {
  background: var(--color-primary);
  border-color: var(--color-primary-border);
}

.consent-input:checked + .consent-box .consent-check {
  display: block;
}

.consent-input:focus-visible + .consent-box {
  outline: 2px solid var(--color-text);
  outline-offset: 2px;
}

.consent-text {
  font-size: var(--font-size-body);
  line-height: var(--line-height-body);
  color: var(--color-text);
}

.consent-required {
  flex-shrink: 0;
  font-size: var(--font-size-small);
  line-height: var(--line-height-body);
  color: var(--color-text-sub);
}

.consent-link {
  display: inline-flex;
  align-items: center;
  flex-shrink: 0;
  gap: var(--space-1);
  font-size: var(--font-size-small);
  line-height: var(--line-height-body);
  color: var(--color-text-sub);
  text-decoration: none;
}

/* 버튼 줄: 오른쪽 정렬 */
.signup-actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-2);
  margin-top: var(--space-4);
}
</style>
