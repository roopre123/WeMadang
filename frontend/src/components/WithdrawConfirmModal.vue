<!--
  WithdrawConfirmModal.vue — 회원 탈퇴 확인 모달 내용 (공통 프레임의 AppModal 안에 넣어 쓴다)
  기준: docs/design/screens/withdraw-confirm.md (모양은 LoginConfirmModal과 같음)
  모달 열고 닫기, 뒤 배경·X 버튼(AppModal의 close), 탈퇴 요청, 이동, 토스트는 부모가 처리한다.

  props:
    submitting: boolean — 탈퇴 요청 보내는 중. true면 두 버튼 비활성 (default: false)

  emits:
    cancel    — [취소] 클릭
    confirm   — [탈퇴하기] 클릭

  사용 예:
    <AppModal :open="open" @close="open = false">
      <WithdrawConfirmModal :submitting="submitting" @cancel="open = false" @confirm="..." />
    </AppModal>
-->
<script setup lang="ts">
withDefaults(defineProps<{
  submitting?: boolean
}>(), {
  submitting: false,
})

const emit = defineEmits<{
  cancel: []
  confirm: []
}>()
</script>

<template>
  <div class="withdraw-confirm">
    <h3 class="text-subheading withdraw-confirm-title">회원 탈퇴</h3>
    <div class="text-body withdraw-confirm-desc">
      <p>탈퇴하면 딜레이 설정이 지워지고 되돌릴 수 없어요.</p>
      <p>게임 기록은 누구 것인지 알 수 없게 바뀌어 남아요.</p>
    </div>
    <div class="withdraw-confirm-actions">
      <button class="btn btn-secondary btn-md" :disabled="submitting" @click="emit('cancel')">취소</button>
      <button class="btn btn-danger btn-md" :disabled="submitting" @click="emit('confirm')">탈퇴하기</button>
    </div>
  </div>
</template>

<style scoped>
/* 제목은 AppModal의 X 버튼과 겹치지 않게 오른쪽을 비운다 */
.withdraw-confirm-title {
  margin-bottom: var(--space-2);
  padding-right: var(--space-5);
}

.withdraw-confirm-desc {
  margin-bottom: var(--space-5);
}

.withdraw-confirm-actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-2);
}
</style>
