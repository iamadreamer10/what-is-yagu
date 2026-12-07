// GET /api/standings (docs/specs/004-F1-야구정보/api.yaml)
import { ApiError, type TeamSummary } from './leaderboard'

export interface StandingRow {
  rank: number
  team: TeamSummary
  games: number
  wins: number
  losses: number
  draws: number
  winPct: number
  gamesBehind: number
  streak: string | null
  teamAvg: number | null
  teamEra: number | null
  koreanSeriesWinner: boolean
}

export interface Standings {
  season: number
  asOf: string
  final: boolean
  teams: StandingRow[]
}

export async function fetchStandings(signal?: AbortSignal): Promise<Standings> {
  const res = await fetch('/api/standings', { signal })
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
