import type { Game, GameCategory, SearchParams } from '@/types/game'

// 서버가 보내 주는 게임 하나
interface ApiGame {
  id: number
  name: string
  description: string
  category: GameCategory
  icon: string | null
  color: string
  screen: string
}

// 서버가 보내 주는 응답 전체
interface ApiGameList {
  games: ApiGame[]
  page: number
  totalPages: number
}

// 화면에 돌려줄 결과
export interface GameList {
  games: Game[]
  page: number
  totalPages: number
}

export async function fetchGames({
  category,
  sort,
  keyword,
  page,
}: SearchParams): Promise<GameList> {
  const params = new URLSearchParams()

  if (category) {
    params.set('category', category)
  }

  params.set('sort', sort)

  if (keyword !== '') {
    params.set('keyword', keyword)
  }

  params.set('page', String(page))

  const res = await fetch('/api/games?' + params.toString(), { method: 'GET' })
  if (!res.ok) throw new Error('게임 목록을 불러오지 못했어요.')

  const data: ApiGameList = await res.json()
  const games: Game[] = data.games.map(toGame)

  return { games, page: data.page, totalPages: data.totalPages }
}

export async function fetchGame(id: string): Promise<Game | null> {
  const res = await fetch('/api/games/' + id, { method: 'GET' })

  if (res.status == 404) return null
  if (!res.ok) throw new Error('게임을 불러오지 못했어요.')

  const data: ApiGame = await res.json()

  return toGame(data)
}

function toGame(game: ApiGame): Game {
  return {
    ...game,
    category: game.category,
    color: game.color.toLowerCase(),
    icon: game.icon ?? '',
  }
}
