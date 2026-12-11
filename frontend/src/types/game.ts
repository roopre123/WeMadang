/** 게임 분류. 백엔드 GameCategory enum과 같은 대문자 */
export type GameCategory = 'QUIZ' | 'DEBATE' | 'INTERVIEW'

/** 게임 정렬. 백엔드 GameSort enum과 같은 대문자 */
export type GameSort = 'DEFAULT' | 'POPULAR'

export interface Game {
  id: number
  name: string
  description: string
  category: GameCategory
  screen: string
  icon: string
  color: string
}

/**
 * 게임 목록 조건.
 * 화면, 주소 쿼리, 게임 목록 API, 웹소켓(GAME_LIST) 모두 이 모양 그대로 씀 (변환 없음)
 */
export type SearchParams = {
  category: GameCategory | null // null = 전체
  sort: GameSort
  keyword: string // '' = 검색어 없음
  page: number
}

export const categoryLabels: Record<GameCategory, string> = {
  QUIZ: '퀴즈형',
  DEBATE: '토론형',
  INTERVIEW: '면담형',
}

export const categoryTabs: { value: GameCategory | null; label: string }[] = [
  { value: null, label: '전체' },
  { value: 'QUIZ', label: categoryLabels.QUIZ },
  { value: 'DEBATE', label: categoryLabels.DEBATE },
  { value: 'INTERVIEW', label: categoryLabels.INTERVIEW },
]

export const sortTabs: { value: GameSort; label: string }[] = [
  { value: 'DEFAULT', label: '기본순' },
  { value: 'POPULAR', label: '인기순' },
]
