// GET /api/stat-guides (docs/specs/004-F1-야구정보/api.yaml StatGuidesResponse)
import { ApiError } from './leaderboard'

export interface StatBand {
  grade: number
  minValue: number
  /** null 이면 끝이 없다 */
  maxValue: number | null
  label: string
  /** 한 줄로 뜻이 안 통할 때만 있다 (D-100) */
  explanation: string | null
  termSlugs: string[]
}

export interface StatCard {
  stat: string
  statName: string
  /** 등급 부문만. 설명 부문은 null (D-098) */
  better: 'HIGH' | 'LOW' | null
  bands: StatBand[]
  /** "어떻게 쌓이나" 설명 */
  note: string | null
  termSlugs: string[]
}

export interface StatGuides {
  basisSeason: number
  batter: StatCard[]
  pitcher: StatCard[]
}

export async function fetchStatGuides(signal?: AbortSignal): Promise<StatGuides> {
  const res = await fetch('/api/stat-guides', { signal })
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
