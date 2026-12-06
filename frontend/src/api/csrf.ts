export function csrfHeaders(): Record<string, string> {
  const cookie = document
    .cookie
    .split('; ')
    .find((c) => c.startsWith('XSRF-TOKEN='))

  if (!cookie) return {}
  // 쿠키 문자열에서 "XSRF-TOKEN=" 뒤쪽만 잘라서 토큰 값으로 사용 (결과는 항상 string)
  const value = cookie.substring('XSRF-TOKEN='.length)

  // URL 인코딩을 풀어서 X-XSRF-TOKEN 헤더로 돌려줌
  return { 'X-XSRF-TOKEN': decodeURIComponent(value) }
}
