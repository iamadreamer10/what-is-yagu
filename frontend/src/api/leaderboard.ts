// GET /api/leaderboards/{stat} (docs/specs/004-F1-야구정보/api.yaml)

export interface TeamSummary {
  code: string
  shortName: string
  fullName: string
  mainColor: string
}

export interface LeaderRow {
  rank: number
  name: string
  team: TeamSummary
  value: number
  valueText: string
  guide: { grade: number; label: string } | null
  searchUrl: string
}

export interface Leaderboard {
  season: number
  asOf: string
  final: boolean
  stat: string
  statName: string
  group: 'BATTER' | 'PITCHER'
  players: LeaderRow[]
}

/** 서버가 준 에러. status 404는 "찾을 수 없어요", 그 밖은 "잠시 뒤에 다시". */
export class ApiError extends Error {
  status: number
  traceId?: string

  constructor(status: number, traceId?: string) {
    super(`API ${status}`)
    this.status = status
    this.traceId = traceId
  }
}

export async function fetchLeaderboard(stat: string, signal?: AbortSignal): Promise<Leaderboard> {
  const res = await fetch(`/api/leaderboards/${encodeURIComponent(stat)}`, { signal })
  if (!res.ok) {
    let traceId: string | undefined
    try {
      traceId = (await res.json()).traceId
    } catch {
      // 본문이 JSON이 아니어도 상태 코드로 판단한다
    }
    throw new ApiError(res.status, traceId)
  }
  return res.json()
}
