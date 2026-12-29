import { useCallback, useContext, useEffect, useRef, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { fetchTeamQuiz, fetchTeamQuizResult, type MatchedTeam, type Question } from '../api/teamQuiz'
import Card from '../components/Card'
import ErrorBox from '../components/ErrorBox'
import External from '../components/External'
import { teamDotClass } from '../teamColors'
import { answeredCount, emptyRun, TeamQuizContext } from '../teamQuiz/run'
import { useApi } from '../useApi'

/** 뜸 들이는 화면을 적어도 이만큼 보인다 (screens.md 3번). */
const WAIT_MS = 2000

const PRIMARY_BUTTON = 'inline-flex min-h-12 items-center rounded-full bg-primary px-5 text-sm font-semibold text-white'

/** 방문 기록에 남기는 것. 첫 질문은 주소로 바로 들어오므로 비어 있다. */
interface Entry {
  runId: string
  /** 0부터. 질문 수와 같으면 결과 화면 */
  step: number
}

/**
 * 응원팀 질문 → 뜸 들이기 → 결과 (docs/specs/009-M2-응원팀/wireframe/screens.md).
 * 주소는 하나이고, 질문마다 방문 기록을 하나씩 쌓아 휴대폰의 뒤로 가기가 앞 질문으로 가게 한다.
 * 기록에는 몇 번째인지만 두고 답은 메모리에 둔다. 그래서 새로 고치면 첫 질문부터다.
 */
export default function TeamQuizPage() {
  const location = useLocation()
  const navigate = useNavigate()
  const { run: stored, update, clear } = useContext(TeamQuizContext)

  const entry = location.state as Entry | null
  const runId = entry?.runId ?? location.key
  const step = entry?.step ?? 0
  const run = stored?.id === runId ? stored : emptyRun(runId)
  // 답이 없는데 뒤쪽 기록에 있으면(새로 고침, "다시 하기", 지난번 기록) 답한 데까지만 보인다
  const current = Math.min(step, answeredCount(run))
  const { questions, answers, result } = run

  // 그때는 방문 기록도 그 질문 자리로 되돌린다. 그래야 뒤로 가기가 옛 결과나 답을 거치지 않는다.
  const rewoundKey = useRef<string | null>(null)
  useEffect(() => {
    if (step === current) {
      rewoundKey.current = null
    } else if (rewoundKey.current !== location.key) {
      rewoundKey.current = location.key
      navigate(current - step)
    }
  }, [step, current, location.key, navigate])

  // 주소가 그대로라 Layout이 맨 위로 올리지 않는다.
  // 뒤로 갈 때 브라우저가 옛 스크롤 자리를 되살리는 것도 이 화면에서만 끈다.
  const hasResult = result !== null
  useEffect(() => {
    window.history.scrollRestoration = 'manual'
    window.scrollTo(0, 0)
  }, [location.key, current, hasResult])
  useEffect(
    () => () => {
      window.history.scrollRestoration = 'auto'
    },
    [],
  )

  const onQuestions = useCallback((q: Question[]) => update(runId, { questions: q }), [update, runId])
  const onResult = useCallback((r: MatchedTeam[]) => update(runId, { result: r }), [update, runId])

  function choose(question: Question, choiceNo: number) {
    update(runId, { answers: { ...answers, [question.questionNo]: choiceNo }, result: null })
    navigate(location.pathname, { state: { runId, step: current + 1 } satisfies Entry })
  }

  let body: React.ReactNode
  if (!questions) {
    body = <QuestionLoader onLoaded={onQuestions} />
  } else if (current < questions.length) {
    const question = questions[current]
    body = (
      <QuestionView
        key={question.questionNo}
        question={question}
        index={current}
        total={questions.length}
        chosen={answers[question.questionNo]}
        onChoose={(choiceNo) => choose(question, choiceNo)}
        onPrevious={() => navigate(-1)}
      />
    )
  } else if (!result) {
    body = <ResultLoader questions={questions} answers={answers} onLoaded={onResult} onRestart={clear} />
  } else if (result.length === 0) {
    body = <NoTeam onRestart={clear} />
  } else {
    body = <ResultView teams={result} onRestart={clear} />
  }

  return (
    <div>
      <h2 className="text-xl font-bold">나에게 맞는 응원팀은?</h2>
      <p className="mt-1 text-sm text-ink-soft">재미로 보는 결과예요</p>
      {/* F1과 함께 쓰는 "다시 시도"도 이 화면에서는 48px 이상으로 한다 */}
      <div className="mt-6 [&_button]:min-h-12">{body}</div>
    </div>
  )
}

function QuestionLoader({ onLoaded }: { onLoaded: (questions: Question[]) => void }) {
  const [attempt, setAttempt] = useState(0)
  const load = useCallback(
    async (signal: AbortSignal) => {
      const questions = await fetchTeamQuiz(signal)
      signal.throwIfAborted()
      onLoaded(questions)
    },
    [onLoaded],
  )
  const state = useApi(load, attempt)
  if (state.kind === 'error' || state.kind === 'notFound') return <ErrorBox onRetry={() => setAttempt((n) => n + 1)} />
  return (
    <div role="status" aria-label="불러오는 중" className="space-y-3">
      <div className="mb-4 h-6 w-2/3 animate-pulse rounded bg-surface" />
      {[0, 1, 2].map((i) => (
        <div key={i} className="h-12 animate-pulse rounded-xl bg-surface-low" />
      ))}
    </div>
  )
}

function QuestionView({
  question,
  index,
  total,
  chosen,
  onChoose,
  onPrevious,
}: {
  question: Question
  index: number
  total: number
  chosen: number | undefined
  onChoose: (choiceNo: number) => void
  onPrevious: () => void
}) {
  return (
    <section aria-label={`질문 ${index + 1}`}>
      <p className="text-xs font-semibold text-ink-soft">
        {total}개 중 {index + 1}번째
      </p>
      <div aria-hidden="true" className="mt-2 h-1.5 overflow-hidden rounded-full bg-surface">
        <div className="h-full rounded-full bg-primary" style={{ width: `${((index + 1) / total) * 100}%` }} />
      </div>
      <h3 className="mt-6 break-words text-lg font-bold">{question.text}</h3>
      <ul className="mt-4 space-y-3">
        {question.choices.map((c) => (
          <li key={c.choiceNo}>
            <button
              type="button"
              aria-pressed={c.choiceNo === chosen}
              onClick={() => onChoose(c.choiceNo)}
              className={`min-h-12 w-full break-words rounded-xl border bg-card px-4 py-3 text-left text-base ${
                c.choiceNo === chosen ? 'border-primary font-semibold text-primary ring-1 ring-primary' : 'border-line'
              }`}
            >
              {c.text}
            </button>
          </li>
        ))}
      </ul>
      {index > 0 && (
        <button type="button" onClick={onPrevious} className="mt-3 min-h-12 pr-4 text-sm font-semibold text-primary">
          ← 이전 질문
        </button>
      )}
    </section>
  )
}

/** 화면을 떠나면(signal) 기다리기를 그만둔다. 떠난 뒤에 옛 답의 결과가 들어오지 않게 한다. */
function wait(ms: number, signal: AbortSignal): Promise<void> {
  return new Promise((resolve, reject) => {
    const timer = setTimeout(resolve, ms)
    signal.addEventListener('abort', () => {
      clearTimeout(timer)
      reject(signal.reason)
    })
  })
}

/** 뜸 들이는 화면. 뜨자마자 답을 보내고, 답이 먼저 와도 WAIT_MS는 채운다. 오류면 기다리지 않는다. */
function ResultLoader({
  questions,
  answers,
  onLoaded,
  onRestart,
}: {
  questions: Question[]
  answers: Record<number, number>
  onLoaded: (teams: MatchedTeam[]) => void
  onRestart: () => void
}) {
  const [attempt, setAttempt] = useState(0)
  const load = useCallback(
    async (signal: AbortSignal) => {
      const body = questions.map(({ questionNo }) => ({ questionNo, choiceNo: answers[questionNo] }))
      const [teams] = await Promise.all([fetchTeamQuizResult(body, signal), wait(WAIT_MS, signal)])
      signal.throwIfAborted()
      onLoaded(teams)
    },
    [questions, answers, onLoaded],
  )
  const state = useApi(load, attempt)
  if (state.kind === 'error' && state.status === 400) {
    return (
      <section role="alert" className="py-10 text-center">
        <p className="text-lg font-bold">답을 다시 골라 주세요</p>
        <button type="button" onClick={onRestart} className={`mt-4 ${PRIMARY_BUTTON}`}>
          첫 질문으로
        </button>
      </section>
    )
  }
  if (state.kind === 'error' || state.kind === 'notFound') return <ErrorBox onRetry={() => setAttempt((n) => n + 1)} />
  return (
    <div role="status" className="py-16 text-center">
      <div aria-hidden="true" className="flex justify-center gap-3">
        {['', '[animation-delay:200ms]', '[animation-delay:400ms]'].map((delay) => (
          <span key={delay} className={`size-3 rounded-full bg-primary motion-safe:animate-waiting-dot ${delay}`} />
        ))}
      </div>
      <p className="mt-5 text-base font-semibold">고른 답을 살펴보고 있어요</p>
    </div>
  )
}

function ResultView({ teams, onRestart }: { teams: MatchedTeam[]; onRestart: () => void }) {
  return (
    <section aria-label="결과">
      <h3 className="text-lg font-bold">이런 팀은 어때요?</h3>
      <ul className="mt-4 space-y-3">
        {teams.map((t) => (
          <li key={t.team.code}>
            <TeamCard matched={t} />
          </li>
        ))}
      </ul>
      <button
        type="button"
        onClick={onRestart}
        className="mt-6 min-h-12 w-full rounded-xl border border-primary bg-card text-sm font-semibold text-primary"
      >
        다시 하기
      </button>
    </section>
  )
}

/** 위(이름과 이유)를 누르면 팀 상세, 아래를 누르면 유튜브 검색. */
function TeamCard({ matched: { team, reason, cheerSong } }: { matched: MatchedTeam }) {
  return (
    <Card>
      <Link to={`/teams/${team.code}`} className="-mx-4 -mt-4 block px-4 pb-3 pt-4">
        <span className="flex items-center gap-3">
          <span aria-hidden="true" className={`h-5 w-1.5 shrink-0 rounded-sm ${teamDotClass(team.code)}`} />
          <span className="flex-1 font-bold">{team.fullName}</span>
          <span aria-hidden="true" className="text-outline">
            ›
          </span>
        </span>
        <span className="mt-2 block break-words text-sm text-ink-soft">{reason}</span>
      </Link>
      <div className="-mb-4 border-t border-line text-sm">
        <External href={cheerSong.youtubeSearchUrl} label={`${team.fullName} 팀 응원가 유튜브에서 찾기 (새 탭)`}>
          <span className="flex min-h-12 items-center">▶ 팀 응원가 유튜브에서 찾기 ↗</span>
        </External>
      </div>
    </Card>
  )
}

/** 모두 "상관없어요"를 골랐을 때 (S3). */
function NoTeam({ onRestart }: { onRestart: () => void }) {
  return (
    <section aria-label="결과" className="py-10 text-center">
      <p className="text-lg font-bold">
        아직은 다 좋은가 봐요.
        <br />
        팀을 한번 둘러볼까요?
      </p>
      <Link to="/standings" className={`mt-6 ${PRIMARY_BUTTON}`}>
        팀 둘러보기
      </Link>
      <div>
        <button type="button" onClick={onRestart} className="mt-2 min-h-12 px-4 text-sm font-semibold text-primary">
          다시 하기
        </button>
      </div>
    </section>
  )
}
