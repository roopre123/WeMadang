<!--
  LegalFramePreview.vue — 이용약관·개인정보 처리방침 화면 미리보기용 내부 페이지 (LegalPreview의 iframe 안에서 열림)
  접속: /preview/legal-frame?doc=terms|privacy&theme=light|dark
  공통 프레임(헤더, 푸터)을 직접 그린다 (route meta noFrame). 탭과 푸터 링크를 누르면 문서가 바뀐다.
  예시 HTML 은 가짜 내용이다. md 변환 라이브러리는 쓰지 않는다.
-->
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'
import LegalView from '@/views/LegalView.vue'

const query = useRoute().query
const doc = ref<'terms' | 'privacy'>(query.doc === 'privacy' ? 'privacy' : 'terms')

const sampleHtml = {
  terms: `
<h1>위마당 이용약관</h1>
<p>버전 1.0 초안 · 시행일 [시행일]</p>
<h2>제1조 (목적과 용어)</h2>
<p>이 약관은 <strong>위마당</strong>(이하 "서비스")의 이용 조건과 운영자와 회원의 권리·의무를 정합니다. 서비스는 치지직 방송에서 시청자와 함께 즐기는 게임을 제공합니다.</p>
<ol>
  <li>"회원"은 치지직 계정으로 가입하고 이 약관에 동의한 스트리머입니다.</li>
  <li>"표출 주소"는 방송 화면(OBS)에 넣는 주소입니다.
    <ul>
      <li>표출 주소는 다시 로그인하면 새로 받습니다.</li>
      <li>다른 사람에게 알려 주지 마세요.</li>
    </ul>
  </li>
  <li>그 밖의 용어는 관련 법령과 일반 관례에 따릅니다.</li>
</ol>
<h2>제2조 (약관의 변경)</h2>
<p>약관을 바꾸면 시행 7일 전에 서비스 화면에 알립니다. 자세한 내용은 <a href="#">개인정보 처리방침</a>을 함께 확인해 주세요.</p>
<table>
  <thead>
    <tr><th>구분</th><th>알리는 시기</th><th>알리는 곳</th></tr>
  </thead>
  <tbody>
    <tr><td>일반 변경</td><td>시행 7일 전</td><td>서비스 화면</td></tr>
    <tr><td>회원에게 불리한 변경</td><td>시행 30일 전</td><td>https://wemadang.example.com/notice/terms-change/2026/12/very-long-address-without-any-break-characters-0123456789abcdefghijklmnopqrstuvwxyz</td></tr>
  </tbody>
</table>
<h2>제3조 (회원의 의무)</h2>
<p>회원은 <strong>다른 사람의 계정</strong>을 쓰거나 서비스 운영을 방해해서는 안 됩니다.</p>
`,
  privacy: `
<h1>위마당 개인정보 처리방침</h1>
<p>버전 1.0 초안 · 시행일 [시행일]</p>
<h2>제1조 (처리하는 개인정보)</h2>
<p>서비스는 가입과 이용에 꼭 필요한 정보만 처리합니다. 채널 ID는 알아볼 수 없는 <strong>회원 식별값</strong>으로 바꿔 저장합니다.</p>
<table>
  <thead>
    <tr><th>항목</th><th>목적</th><th>보관</th></tr>
  </thead>
  <tbody>
    <tr><td>회원 식별값</td><td>계정 구분</td><td>탈퇴할 때까지</td></tr>
    <tr><td>딜레이 값</td><td>설정 저장</td><td>탈퇴할 때까지</td></tr>
    <tr><td>접속 기록 (https://wemadang.example.com/api/auth/callback?code=abcdefghijklmnopqrstuvwxyz0123456789&state=abcdefghijklmnopqrstuvwxyz)</td><td>보안</td><td>[보관 기간]</td></tr>
  </tbody>
</table>
<h2>제2조 (쿠키)</h2>
<p>로그인 유지를 위해 쿠키를 씁니다. 브라우저의 사이트별 쿠키 관리에서 거부할 수 있습니다.</p>
<h2>제9조 (권리 침해 신고)</h2>
<p>아래 기관에 문의할 수 있습니다.</p>
<ol>
  <li>개인정보침해신고센터
    <ul>
      <li>전화 118</li>
      <li>누리집 <a href="#">privacy.kisa.or.kr</a></li>
    </ul>
  </li>
  <li>경찰청 사이버수사국
    <ul>
      <li>전화 182</li>
    </ul>
  </li>
</ol>
`,
}

const html = computed(() => sampleHtml[doc.value])

onMounted(() => {
  const theme = query.theme
  if (theme === 'light' || theme === 'dark') {
    document.documentElement.dataset.theme = theme
  }
})
</script>

<template>
  <div class="app-layout">
    <AppHeader :logged-in="false" active-menu="" />
    <main class="app-main">
      <LegalView :doc="doc" :html="html" @select="doc = $event" />
    </main>
    <AppFooter :active-legal="doc" @open-legal="doc = $event" />
  </div>
</template>
