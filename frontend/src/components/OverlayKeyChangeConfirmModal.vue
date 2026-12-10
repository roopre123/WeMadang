<!--
  OverlayKeyChangeConfirmModal.vue — 방송 화면 주소 변경 확인 모달 내용 (공통 프레임의 AppModal 안에 넣어 쓴다)
  기준: docs/design/screens/overlay-key-change-confirm.md (모양은 WithdrawConfirmModal과 같음)
  모달 열고 닫기, 뒤 배경·X 버튼(AppModal의 close), 주소 변경 요청, 새 주소 반영, 토스트는 부모가 처리한다.

  props:
    submitting: boolean — 변경 요청 보내는 중. true면 두 버튼 비활성 (default: false)

  emits:
    cancel    — [취소] 클릭
    confirm   — [변경하기] 클릭

  사용 예:
    <AppModal :open="open" @close="open = false">
      <OverlayKeyChangeConfirmModal :submitting="submitting" @cancel="open = false" @confirm="..." />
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
  <div class="key-change-confirm">
    <h3 class="text-subheading key-change-confirm-title">방송 화면 주소 변경</h3>
    <div class="text-body key-change-confirm-desc">
      <p>주소를 바꾸면 지금 OBS에 넣어둔 주소는 바로 안 나와요.</p>
      <p>미리보기는 새 주소로 바로 바뀌지만, OBS에는 새 주소를 직접 다시 넣어야 해요.</p>
      <p>방송 중이라면 방송 화면이 사라지니 주의해주세요.</p>
    </div>
    <div class="key-change-confirm-actions">
      <button class="btn btn-secondary btn-md" :disabled="submitting" @click="emit('cancel')">취소</button>
      <button class="btn btn-danger btn-md" :disabled="submitting" @click="emit('confirm')">변경하기</button>
    </div>
  </div>
</template>

<style scoped>
/* 제목은 AppModal의 X 버튼과 겹치지 않게 오른쪽을 비운다 */
.key-change-confirm-title {
  margin-bottom: var(--space-2);
  padding-right: var(--space-5);
}

.key-change-confirm-desc {
  margin-bottom: var(--space-5);
}

.key-change-confirm-actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-2);
}
</style>
