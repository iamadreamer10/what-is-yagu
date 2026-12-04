// 기록 부문 목록. 서버의 StatCode와 같다 (api.yaml). 이름은 화면에 쓰는 말이다.
export type Group = 'BATTER' | 'PITCHER'

export interface StatItem {
  code: string
  name: string
  group: Group
}

export const STATS: StatItem[] = [
  { code: 'avg', name: '타율', group: 'BATTER' },
  { code: 'hr', name: '홈런', group: 'BATTER' },
  { code: 'rbi', name: '타점', group: 'BATTER' },
  { code: 'r', name: '득점', group: 'BATTER' },
  { code: 'sb', name: '도루', group: 'BATTER' },
  { code: 'obp', name: '출루율', group: 'BATTER' },
  { code: 'slg', name: '장타율', group: 'BATTER' },
  { code: 'ops', name: 'OPS', group: 'BATTER' },
  { code: 'era', name: '평균자책점', group: 'PITCHER' },
  { code: 'w', name: '승리', group: 'PITCHER' },
  { code: 'hld', name: '홀드', group: 'PITCHER' },
  { code: 'sv', name: '세이브', group: 'PITCHER' },
  { code: 'so', name: '탈삼진', group: 'PITCHER' },
  { code: 'ip', name: '이닝', group: 'PITCHER' },
  { code: 'whip', name: 'WHIP', group: 'PITCHER' },
]

export const DEFAULT_STAT = 'hr'

export function findStat(code: string | null): StatItem | undefined {
  return STATS.find((s) => s.code === code)
}
