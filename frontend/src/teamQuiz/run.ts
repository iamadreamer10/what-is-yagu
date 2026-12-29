import { createContext } from 'react'
import type { MatchedTeam, Question } from '../api/teamQuiz'

/**
 * 한 번 해 보는 동안의 기억. 메모리에만 두므로 새로 고치면 사라진다.
 * 팀 상세에 다녀와도 결과가 남아 있어야 해서 화면이 아니라 앱 전체(TeamQuizProvider)에 둔다.
 */
export interface Run {
  /** 첫 질문 화면의 방문 기록 키. 다른 때 들어온 기록과 섞이지 않게 한다 */
  id: string
  /** 아직 불러오지 않았으면 null */
  questions: Question[] | null
  /** questionNo → choiceNo */
  answers: Record<number, number>
  /** 아직 받지 않았거나 답을 바꿨으면 null */
  result: MatchedTeam[] | null
}

export function emptyRun(id: string): Run {
  return { id, questions: null, answers: {}, result: null }
}

/** 첫 질문부터 끊기지 않고 답한 질문 수. 이보다 뒤의 화면은 보일 수 없다. */
export function answeredCount(run: Run): number {
  if (!run.questions) return 0
  const i = run.questions.findIndex((q) => run.answers[q.questionNo] === undefined)
  return i === -1 ? run.questions.length : i
}

export interface TeamQuizStore {
  run: Run | null
  /** id의 기억에 더한다. 지금 기억이 다른 것이면 새로 시작한다. */
  update: (id: string, patch: Partial<Omit<Run, 'id'>>) => void
  /** 답과 결과, 받아 둔 질문을 모두 지운다. */
  clear: () => void
}

export const TeamQuizContext = createContext<TeamQuizStore>({ run: null, update: () => {}, clear: () => {} })
