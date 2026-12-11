import type { Game } from '@/types/game'

// 미리보기용 가짜 게임. 화면 설명 예시 데이터 + 긴 이름 + 긴 설명 + 아이콘 없는 게임 포함
export const baseGames: Omit<Game, 'id'>[] = [
  {
    name: '밸런스 토론',
    description: '편 나눠 투표하고 토론해요.',
    category: 'DEBATE',
    screen: 'DEBATE',
    icon: 'scale',
    color: 'purple',
  },
  {
    name: '1:1 면담 (진실의 방)',
    description: '시청자 한 명을 뽑아 대화해요.',
    category: 'INTERVIEW',
    screen: 'INTERVIEW',
    icon: 'messages',
    color: 'amber',
  },
  {
    name: '스무고개',
    description: '질문하며 정답을 좁혀요.',
    category: 'QUIZ',
    screen: 'QUIZ',
    icon: 'question-mark',
    color: 'teal',
  },
  {
    name: '독서 퀴즈',
    description: '책 제목과 작가를 맞혀요. (book — 예전 목록에 없던 아이콘)',
    category: 'QUIZ',
    screen: 'QUIZ',
    icon: 'book',
    color: 'amber',
  },
  {
    name: '축구 퀴즈',
    description: '선수와 경기를 맞혀요. (ball-football — 예전 목록에 없던 아이콘)',
    category: 'QUIZ',
    screen: 'QUIZ',
    icon: 'ball-football',
    color: 'green',
  },
  {
    name: '동네 지도 퀴즈',
    description: '지도에서 동네를 찾아요. (map — 예전 목록에 없던 아이콘)',
    category: 'QUIZ',
    screen: 'QUIZ',
    icon: 'map',
    color: 'teal',
  },
  {
    name: '틀린 아이콘 이름',
    description: '없는 이름이면 분류 기본 아이콘과 gray 색을 써요. (not-a-real-icon)',
    category: 'QUIZ',
    screen: 'QUIZ',
    icon: 'not-a-real-icon',
    color: 'pink',
  },
  {
    name: '유튜브 랭킹 퀴즈 시즌2',
    description: '순위를 맞혀요.',
    category: 'QUIZ',
    screen: 'QUIZ',
    icon: 'trophy',
    color: 'pink',
  },
  {
    name: '국기 퀴즈',
    description:
      '국기를 보고 나라 이름을 맞혀요. 채팅으로 정답을 입력하면 가장 빨리 맞힌 시청자가 점수를 얻어요. 설명이 아주 길어서 두 줄을 넘어가는 경우도 확인해요.',
    category: 'QUIZ',
    screen: 'QUIZ',
    icon: 'flag',
    color: 'green',
  },
  {
    name: '노래 퀴즈',
    description: '앞부분만 듣고 제목을 맞혀요.',
    category: 'QUIZ',
    screen: 'QUIZ',
    icon: 'music',
    color: 'gray',
  },
  {
    name: '영화 장면 퀴즈',
    description: '장면을 보고 영화를 맞혀요.',
    category: 'QUIZ',
    screen: 'QUIZ',
    icon: 'movie',
    color: 'purple',
  },
  {
    name: '아이콘 없는 토론',
    description: '아이콘이 없으면 분류 기본 아이콘과 gray 색을 써요.',
    category: 'DEBATE',
    screen: 'DEBATE',
    icon: '',
    color: '',
  },
  {
    name: '상식 퀴즈',
    description: '상식 문제를 풀어요.',
    category: 'QUIZ',
    screen: 'QUIZ',
    icon: 'bulb',
    color: 'amber',
  },
  {
    name: '세계 지도 퀴즈',
    description: '지도에서 나라를 찾아요.',
    category: 'QUIZ',
    screen: 'QUIZ',
    icon: 'world',
    color: 'teal',
  },
  {
    name: '게임 이름 퀴즈',
    description: '게임 장면을 보고 이름을 맞혀요.',
    category: 'QUIZ',
    screen: 'QUIZ',
    icon: 'device-gamepad-2',
    color: 'pink',
  },
  {
    name: '찬반 토론',
    description: '한 주제로 찬성과 반대를 나눠요.',
    category: 'DEBATE',
    screen: 'DEBATE',
    icon: 'scale',
    color: 'green',
  },
  {
    name: '시청자 면담',
    description: '시청자와 차례로 대화해요.',
    category: 'INTERVIEW',
    screen: 'INTERVIEW',
    icon: 'messages',
    color: 'purple',
  },
]


export function makeGames(total: number): Game[] {
  return Array.from({ length: total }, (_, i) => {
    const base = baseGames[i % baseGames.length]!
    const round = Math.floor(i / baseGames.length)
    return { ...base, id: i + 1, name: round > 0 ? `${base.name} ${round + 1}` : base.name }
  })
}
