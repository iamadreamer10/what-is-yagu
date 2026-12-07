// GET /api/teams/{code} (docs/specs/004-F1-야구정보/api.yaml TeamDetail)
import { ApiError, type TeamSummary } from './leaderboard'
import type { StandingRow } from './standings'

export interface TeamDetail {
  code: string
  shortName: string
  fullName: string
  city: string
  mainColor: string
  officialSiteUrl: string
  championships: { count: number; years: { year: number; nameThen: string; note: string | null }[] }
  standing: { season: number; asOf: string; final: boolean; row: StandingRow } | null
  featuredPlayers: { season: number | null; players: FeaturedPlayer[] }
  notes: string[]
  topPlayers: TopPlayer[]
  cheerSong: { title: string; youtubeUrl: string } | null
  stadium: Stadium
}

export interface FeaturedPlayer {
  name: string
  positionGroup: 'BATTER' | 'PITCHER'
  fact: string
  searchUrl: string
}

export interface TopPlayer {
  name: string
  searchUrl: string
  records: { stat: string; statName: string; rank: number; valueText: string }[]
}

export interface Stadium {
  name: string
  note: string | null
  sharedWith: TeamSummary[]
  openedYear: number | null
  capacity: number | null
  roof: 'OUTDOOR' | 'DOME' | null
  mapSearchUrl: string
  foodSearchUrl: string
}

export async function fetchTeam(code: string, signal?: AbortSignal): Promise<TeamDetail> {
  const res = await fetch(`/api/teams/${encodeURIComponent(code)}`, { signal })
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
