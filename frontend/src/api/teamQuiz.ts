// GET /api/team-quiz, POST /api/team-quiz/result (docs/specs/009-M2-응원팀/api.yaml)
import { ApiError, type TeamSummary } from './leaderboard'

export interface Question {
  questionNo: number
  text: string
  /** 마지막은 늘 "상관없어요" */
  choices: { choiceNo: number; text: string }[]
}

export interface Answer {
  questionNo: number
  choiceNo: number
}

export interface MatchedTeam {
  team: TeamSummary
  reason: string
  /** 링크는 늘 있다 (D-092) */
  cheerSong: { title: string | null; youtubeSearchUrl: string }
}

async function request<T>(url: string, init: RequestInit): Promise<T> {
  const res = await fetch(url, init)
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

export async function fetchTeamQuiz(signal?: AbortSignal): Promise<Question[]> {
  return (await request<{ questions: Question[] }>('/api/team-quiz', { signal })).questions
}

/** 앞선 팀부터 1~3개. 모두 "상관없어요"면 빈 목록이다 (오류가 아니다). */
export async function fetchTeamQuizResult(answers: Answer[], signal?: AbortSignal): Promise<MatchedTeam[]> {
  const body = await request<{ teams: MatchedTeam[] }>('/api/team-quiz/result', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ answers }),
    signal,
  })
  return body.teams
}
