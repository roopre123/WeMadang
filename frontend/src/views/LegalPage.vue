<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { marked } from 'marked'
import LegalView from '@/views/LegalView.vue'

// md 파일을 빌드할 때 문자열로 불러옴 (Vite 기능, 끝에 ?raw)
import termsMd from '@/content/legal/terms.md?raw'
import privacyMd from '@/content/legal/privacy.md?raw'

// 어느 문서인지는 라우터가 넘겨줌 (/terms → 'terms', /privacy → 'privacy')
const props = defineProps<{ doc: 'terms' | 'privacy' }>()
const router = useRouter()

// 지금 문서의 md → HTML. async: false 라 결과가 바로 문자열
const html = computed(() =>
  marked.parse(props.doc === 'terms' ? termsMd : privacyMd, { async: false }),
)

// 탭을 누르면 다른 문서 주소로 (같은 문서면 무시)
function onSelect(doc: 'terms' | 'privacy') {
  if (doc !== props.doc) router.push('/' + doc)
}
</script>

<template>
  <LegalView :doc="doc" :html="html" @select="onSelect" />
</template>
