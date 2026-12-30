import { TEAM_QUIZ_OPEN } from './open'

export const TEAM_QUIZ_PATH = '/team-quiz'

/** 응원팀 버튼과 화면을 보일지. 배포본(production 빌드)에서는 여는 값을 따르고, 개발 서버에서는 늘 보인다. */
export function isTeamQuizVisible(): boolean {
  return TEAM_QUIZ_OPEN || import.meta.env.DEV
}
