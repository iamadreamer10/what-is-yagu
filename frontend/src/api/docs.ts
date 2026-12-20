// GET /api/docs, GET /api/docs/{slug} (docs/specs/004-F1-야구정보/api.yaml DocListResponse, DocDetail)
import { ApiError } from './leaderboard'

export type DocKind = 'BASICS' | 'LEAGUE' | 'STAT_MORE'
export type Who = 'PITCHER' | 'BATTER' | 'RUNNER' | 'FIELDER' | 'UMPIRE_BENCH' | 'STANDS'
export type Emotion = 'CHEER' | 'SIGH' | 'TENSE' | 'BUZZ'

export const WHO_LABEL: Record<Who, string> = {
  PITCHER: '투수',
  BATTER: '타자',
  RUNNER: '주자',
  FIELDER: '야수',
  UMPIRE_BENCH: '심판·벤치',
  STANDS: '관중석',
}

export const EMOTION_LABEL: Record<Emotion, string> = { CHEER: '환호', SIGH: '한숨', TENSE: '긴장', BUZZ: '웅성' }

export interface DocSummary {
  slug: string
  title: string
  kind: DocKind
  who: Who[]
}

export interface Video {
  videoId: string
  title: string
  /** 세로 영상(쇼츠) (D-127) */
  vertical: boolean
}

export interface DocDetail {
  slug: string
  title: string
  kind: DocKind
  /** Markdown 글 (굵게, 목록) */
  definition: string
  explanation: string
  /** null 이면 밈 칸을 숨긴다 (AC-F1-14) */
  meme: string | null
  memeVideo: Video | null
  sceneVideo: Video | null
  diagram: { url: string; alt: string } | null
  who: Who[]
  emotions: Emotion[]
  related: { slug: string; title: string }[]
  /** 기록 읽는 법 부문 카드 링크 (D-116) */
  statLinks: { stat: string; label: string }[]
}

async function get<T>(url: string, signal?: AbortSignal): Promise<T> {
  const res = await fetch(url, { signal })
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

export async function fetchDocs(kind?: DocKind, who?: Who, signal?: AbortSignal): Promise<DocSummary[]> {
  const params = new URLSearchParams()
  if (kind) params.set('kind', kind)
  if (who) params.set('who', who)
  const query = params.toString()
  const body = await get<{ docs: DocSummary[] }>(`/api/docs${query ? `?${query}` : ''}`, signal)
  return body.docs
}

export function fetchDoc(slug: string, signal?: AbortSignal): Promise<DocDetail> {
  return get<DocDetail>(`/api/docs/${encodeURIComponent(slug)}`, signal)
}

/** 유튜브 썸네일, 화면 안 재생, 새 탭 주소 (D-107, D-127). */
export function youtubeThumb(videoId: string) {
  return `https://i.ytimg.com/vi/${videoId}/hqdefault.jpg`
}

/** 썸네일을 누른 뒤에만 부른다. 누른 다음이라 바로 재생한다. */
export function youtubeEmbed(videoId: string) {
  return `https://www.youtube-nocookie.com/embed/${videoId}?autoplay=1&playsinline=1&rel=0`
}

export function youtubeUrl(videoId: string) {
  return `https://www.youtube.com/watch?v=${videoId}`
}
