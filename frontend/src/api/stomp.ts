import { Client, TickerStrategy } from '@stomp/stompjs'

async function fetchCsrfHeader(): Promise<Record<string, string>> {
  const res = await fetch('/api/auth/csrf')
  if (!res.ok) throw new Error('csrf')
  const data = await res.json() // { headerName, parameterName, token }
  return { [data.headerName]: data.token }
}

export function createStompClient(): Client {
  const protocol = location.protocol === 'https:' ? 'wss' : 'ws'

  const client = new Client({
    brokerURL: `${protocol}://${location.host}/api/ws`,
    reconnectDelay: 5000,
    heartbeatStrategy: TickerStrategy.Worker, // 가려진 탭에서도 하트비트가 늦지 않게 별도 스레드에서 보냄
  })

  // 토큰을 그때그때 새로 받아서 CONNECT 헤더에 넣음 → 쿠키가 바뀌어도 맞는 토큰으로 연결
  client.beforeConnect = async () => {
    try {
      client.connectHeaders = await fetchCsrfHeader()
    } catch {
      //
      client.connectHeaders = {}
    }
  }

  return client
}
