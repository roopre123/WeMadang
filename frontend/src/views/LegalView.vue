<!--
  LegalView.vue — 이용약관·개인정보 처리방침 화면 (조작 화면, 두 문서가 같이 씀)
  기준: docs/design/screens/legal.md, docs/legal/README.md
  헤더/푸터는 공통 프레임이 그린다. 방송 패널 없음.

  props:
    doc: 'terms' | 'privacy'   — 지금 보는 문서 (탭 선택 표시)
    html: string               — 문서 본문 HTML (부모가 md를 바꿔서 넘김). v-html 로 그대로 그린다

  emits:
    select('terms' | 'privacy') — 문서 탭 클릭 (지금 문서를 다시 눌러도 보냄. 이동은 부모가 처리)

  v-html 은 우리가 쓴 문서에만 쓴다 (사용자 입력 금지). 본문 태그 스타일은 :deep() 으로 준다.
-->
<script setup lang="ts">
type LegalDoc = 'terms' | 'privacy'

defineProps<{
  doc: LegalDoc
  html: string
}>()

const emit = defineEmits<{
  select: [doc: LegalDoc]
}>()

const tabs: { doc: LegalDoc, label: string }[] = [
  { doc: 'terms', label: '이용약관' },
  { doc: 'privacy', label: '개인정보 처리방침' },
]
</script>

<template>
  <section class="legal-view">
    <div class="legal-box">
      <div class="legal-tabs">
        <button
          v-for="tab in tabs" :key="tab.doc"
          class="btn btn-sm btn-option" :class="{ selected: doc === tab.doc }"
          type="button"
          @click="emit('select', tab.doc)"
        >{{ tab.label }}</button>
      </div>

      <!-- eslint-disable-next-line vue/no-v-html -->
      <article class="legal-body" v-html="html" />
    </div>
  </section>
</template>

<style scoped>
/* 위 여백 64 (헤더 아래부터), 아래 여백 64 (푸터 위까지). 글 폭 800을 가로 가운데 */
.legal-view {
  padding: var(--space-7) var(--space-4);
}

.legal-box {
  width: 100%;
  max-width: var(--legal-width);
  margin: 0 auto;
  color: var(--color-text);
}

.legal-tabs {
  display: flex;
  justify-content: flex-start;
  gap: var(--space-2);
}

.legal-body {
  margin-top: var(--space-5);
  font-size: var(--font-size-body);
  line-height: var(--line-height-body);
  color: var(--color-text);
}

/* ---- 받은 HTML 안의 태그 ---- */
.legal-body :deep(h1) {
  margin: 0;
  font-size: var(--font-size-heading);
  font-weight: var(--font-weight-bold);
  line-height: var(--line-height-heading);
  color: var(--color-text);
}

/* h1 바로 다음 p = 버전 · 시행일 줄 */
.legal-body :deep(h1 + p) {
  margin: var(--space-2) 0 0;
  padding-bottom: var(--space-4);
  border-bottom: 1px solid var(--color-border);
  font-size: var(--font-size-small);
  color: var(--color-text-sub);
}

.legal-body :deep(h2) {
  margin: var(--space-6) 0 var(--space-panel);
  font-size: var(--font-size-subheading);
  font-weight: var(--font-weight-bold);
  line-height: var(--line-height-heading);
}

.legal-body :deep(h2:first-of-type) {
  margin-top: var(--space-5);
}

.legal-body :deep(p) {
  margin: 0 0 var(--space-panel);
}

.legal-body :deep(ol),
.legal-body :deep(ul) {
  margin: 0 0 var(--space-panel);
  padding-left: var(--space-4);
}

/* base.css가 목록 기호를 지우므로 본문 안에서 다시 켠다 (번호는 들여쓰기 24 안쪽에 놓임) */
.legal-body :deep(ol) {
  list-style: decimal;
}

.legal-body :deep(ul) {
  list-style: disc;
}

.legal-body :deep(li + li) {
  margin-top: var(--space-1);
}

.legal-body :deep(li > ul),
.legal-body :deep(li > ol) {
  margin: var(--space-1) 0 0;
}

.legal-body :deep(strong) {
  font-weight: var(--font-weight-bold);
}

.legal-body :deep(a) {
  color: var(--color-text);
  text-decoration: underline;
}

.legal-body :deep(table) {
  width: 100%;
  margin: var(--space-3) 0;
  border-collapse: collapse;
}

.legal-body :deep(th),
.legal-body :deep(td) {
  padding: var(--space-2) var(--space-panel);
  border: 1px solid var(--color-border);
  font-size: var(--font-size-small);
  overflow-wrap: anywhere;
}

.legal-body :deep(th) {
  background: var(--color-surface);
  font-weight: var(--font-weight-bold);
  text-align: left;
}

.legal-body :deep(td) {
  vertical-align: top;
}
</style>
