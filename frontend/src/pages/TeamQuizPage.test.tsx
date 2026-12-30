import { act, fireEvent, render, screen, within } from '@testing-library/react'
import { useEffect } from 'react'
import { MemoryRouter, useNavigate, type InitialEntry, type NavigateFunction } from 'react-router'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import App from '../App'
import type { MatchedTeam, Question } from '../api/teamQuiz'

// L1: 화면만. 서버 응답은 api.yaml 모양의 가짜로 막는다. 글은 모두 "(임시)"다.
// 시간은 가짜 시계로 넘긴다. 뒤로 가기는 메모리 방문 기록에서 -1로 움직인다.

const gate = vi.hoisted(() => ({ open: false }))
vi.mock('../teamQuiz/open', () => ({
  get TEAM_QUIZ_OPEN() {
    return gate.open
  },
}))

const NOTICE = '재미로 보는 결과예요'
const WAITING = '고른 답을 살펴보고 있어요'
const NEUTRAL = '상관없어요'

/** choiceCounts의 숫자는 "상관없어요"를 뺀 선택지 수 */
function quiz(...choiceCounts: number[]): Question[] {
  return choiceCounts.map((count, i) => ({
    questionNo: i + 1,
    text: `(임시) 질문 ${i + 1}`,
    choices: [
      ...Array.from({ length: count }, (_, c) => ({ choiceNo: c + 1, text: `(임시) 선택지 ${c + 1}` })),
      { choiceNo: count + 1, text: NEUTRAL },
    ],
  }))
}

const TEAMS: MatchedTeam[] = [
  {
    team: { code: 'nc', shortName: 'NC', fullName: 'NC 다이노스', mainColor: '남색·금색' },
    reason: '(임시) 이유 문장 하나',
    cheerSong: { title: '(임시) 곡', youtubeSearchUrl: 'https://www.youtube.com/results?search_query=nc' },
  },
  {
    team: { code: 'lotte', shortName: '롯데', fullName: '롯데 자이언츠', mainColor: '남색·빨강' },
    reason: '(임시) 이유 문장 둘. (임시) 색 이유 문장',
    cheerSong: { title: null, youtubeSearchUrl: 'https://www.youtube.com/results?search_query=lotte' },
  },
]

interface Reply {
  status: number
  body: unknown
}
const ok = (body: unknown): Reply => ({ status: 200, body })
const fail = (status: number): Reply => ({ status, body: { code: 'X', message: 'x', traceId: 't' } })

/** 부를 때마다 앞에서부터 하나씩 쓰고, 마지막 것은 계속 쓴다. */
function server(questions: Reply[], results: (Reply | Promise<Reply>)[] = [ok({ teams: TEAMS })]) {
  const take = <T,>(list: T[]) => (list.length > 1 ? list.shift()! : list[0])
  const sent: { questionNo: number; choiceNo: number }[][] = []
  let quizCalls = 0
  vi.stubGlobal(
    'fetch',
    vi.fn(async (url: string, init?: RequestInit) => {
      let reply: Reply
      if (url === '/api/team-quiz') {
        quizCalls++
        reply = take(questions)
      } else if (url === '/api/team-quiz/result') {
        expect(init?.method).toBe('POST')
        sent.push(JSON.parse(String(init?.body)).answers)
        reply = await take(results)
      } else {
        // 다른 화면(홈, 팀 상세)은 이 테스트의 관심이 아니다. 응답이 오지 않는다
        return new Promise(() => {})
      }
      return { ok: reply.status < 300, status: reply.status, json: () => Promise.resolve(reply.body) }
    }),
  )
  return { sent, quizCalls: () => quizCalls }
}

let navigate: NavigateFunction
function GrabNavigate() {
  const go = useNavigate()
  useEffect(() => {
    navigate = go
  }, [go])
  return null
}

const pass = (ms: number) => act(() => vi.advanceTimersByTimeAsync(ms))

async function open(entries: InitialEntry[] = ['/team-quiz']) {
  const view = render(
    <MemoryRouter initialEntries={entries}>
      <GrabNavigate />
      <App />
    </MemoryRouter>,
  )
  await pass(0)
  return view
}

async function click(element: HTMLElement) {
  fireEvent.click(element)
  await pass(0)
}
const pick = (name: string) => click(screen.getByRole('button', { name }))
async function back() {
  await act(async () => navigate(-1))
  await pass(0)
}

const question = (n: number) => screen.queryByRole('heading', { name: `(임시) 질문 ${n}` })
const resultTitle = () => screen.queryByRole('heading', { name: '이런 팀은 어때요?' })
const quizButton = () => screen.queryByRole('link', { name: '내 응원팀은?' })
const pressed = () => screen.queryAllByRole('button', { pressed: true }).map((b) => b.textContent)

/** 질문 2개짜리에서 결과까지 간다. */
async function toResult() {
  await pick('(임시) 선택지 1')
  await pick('(임시) 선택지 2')
  await pass(2000)
  expect(resultTitle()).toBeInTheDocument()
}

beforeEach(() => {
  gate.open = false
  vi.useFakeTimers()
})
afterEach(() => {
  vi.useRealTimers()
  vi.unstubAllGlobals()
})

describe('응원팀 질문·결과 화면 (F2, L1)', () => {
  it('AC-F2-12 질문, 뜸 들이는, 결과 화면에 모두 "재미로 보는 결과예요"가 있다', async () => {
    server([ok({ questions: quiz(2) })])
    await open()
    expect(question(1)).toBeInTheDocument()
    expect(screen.getByText(NOTICE)).toBeInTheDocument()
    await pick('(임시) 선택지 1')
    expect(screen.getByText(WAITING)).toBeInTheDocument()
    expect(screen.getByText(NOTICE)).toBeInTheDocument()
    await pass(2000)
    expect(resultTitle()).toBeInTheDocument()
    expect(screen.getByText(NOTICE)).toBeInTheDocument()
  })

  it('AC-F2-12 불러오는 중, 서버 오류, 400, 팀 없음에도 안내가 남는다', async () => {
    server([fail(500), ok({ questions: quiz(1) })], [fail(400), ok({ teams: [] })])
    render(
      <MemoryRouter initialEntries={['/team-quiz']}>
        <App />
      </MemoryRouter>,
    )
    expect(screen.getByRole('status', { name: '불러오는 중' })).toBeInTheDocument()
    expect(screen.getByText(NOTICE)).toBeInTheDocument()
    await pass(0)
    expect(screen.getByText('잠시 뒤에 다시 시도해 주세요')).toBeInTheDocument()
    expect(screen.getByText(NOTICE)).toBeInTheDocument()
    await pick('다시 시도')
    await pick(NEUTRAL)
    expect(screen.getByText('답을 다시 골라 주세요')).toBeInTheDocument()
    expect(screen.getByText(NOTICE)).toBeInTheDocument()
    await pick('첫 질문으로')
    await pick(NEUTRAL)
    await pass(2000)
    expect(screen.getByText(/아직은 다 좋은가 봐요/)).toBeInTheDocument()
    expect(screen.getByText(NOTICE)).toBeInTheDocument()
  })

  it('AC-F2-15 답은 뜸 들이는 화면이 뜰 때 바로 보내고, 답이 먼저 와도 2초를 채운 뒤 결과가 나온다', async () => {
    const { sent } = server([ok({ questions: quiz(2, 2) })])
    await open()
    await pick('(임시) 선택지 1')
    expect(sent).toHaveLength(0)
    await pick(NEUTRAL)
    expect(sent).toEqual([[{ questionNo: 1, choiceNo: 1 }, { questionNo: 2, choiceNo: 3 }]])
    await pass(1999)
    expect(screen.getByText(WAITING)).toBeInTheDocument()
    expect(resultTitle()).not.toBeInTheDocument()
    await pass(1)
    expect(resultTitle()).toBeInTheDocument()
    expect(screen.queryByText(WAITING)).not.toBeInTheDocument()
  })

  it('AC-F2-15 답이 2초보다 늦으면 올 때까지 기다린다', async () => {
    let arrive: (reply: Reply) => void = () => {}
    server([ok({ questions: quiz(1) })], [new Promise<Reply>((resolve) => (arrive = resolve))])
    await open()
    await pick('(임시) 선택지 1')
    await pass(5000)
    expect(screen.getByText(WAITING)).toBeInTheDocument()
    arrive(ok({ teams: TEAMS }))
    await pass(0)
    expect(resultTitle()).toBeInTheDocument()
  })

  it('AC-F2-15 팀 상세에서 뒤로 돌아오면 뜸 들이지 않고 같은 결과가 바로 보인다', async () => {
    const { sent } = server([ok({ questions: quiz(2, 2) })])
    await open()
    await toResult()
    await click(screen.getByRole('link', { name: /NC 다이노스.*\(임시\) 이유 문장 하나/ }))
    expect(resultTitle()).not.toBeInTheDocument()
    await back()
    expect(resultTitle()).toBeInTheDocument()
    expect(screen.queryByText(WAITING)).not.toBeInTheDocument()
    expect(sent).toHaveLength(1)
  })

  it('AC-F2-15 뜸 들이는 화면에서 뒤로 가면 마지막 질문이고, 늦게 온 결과가 끼어들지 않는다', async () => {
    const { sent } = server([ok({ questions: quiz(2, 2) })])
    await open()
    await pick('(임시) 선택지 1')
    await pick('(임시) 선택지 2')
    await pass(500)
    await back()
    expect(question(2)).toBeInTheDocument()
    await pass(5000)
    expect(question(2)).toBeInTheDocument()
    // 떠난 사이에 결과가 저장됐다면 앞으로 갔을 때 바로 보일 것이다
    await act(async () => navigate(1))
    await pass(0)
    expect(screen.getByText(WAITING)).toBeInTheDocument()
    await back()
    await pick('(임시) 선택지 1')
    expect(screen.getByText(WAITING)).toBeInTheDocument()
    expect(sent.at(-1)).toEqual([{ questionNo: 1, choiceNo: 1 }, { questionNo: 2, choiceNo: 1 }])
  })

  it('AC-F2-14 "다시 하기"를 누르면 첫 질문부터이고 앞의 답이 남지 않는다', async () => {
    server([ok({ questions: quiz(2, 2) })])
    await open()
    await toResult()
    await pick('다시 하기')
    expect(question(1)).toBeInTheDocument()
    expect(pressed()).toEqual([])
    await pick('(임시) 선택지 2')
    expect(question(2)).toBeInTheDocument()
    expect(pressed()).toEqual([])
    await pick('(임시) 선택지 1')
    expect(screen.getByText(WAITING)).toBeInTheDocument()
  })

  it('AC-F2-14 "다시 하기" 뒤에 뒤로 가면 앞의 답과 결과가 아니라 들어오기 전 화면이 나온다', async () => {
    server([ok({ questions: quiz(2, 2) })])
    await open(['/'])
    await click(quizButton()!)
    await toResult()
    await pick('다시 하기')
    await back()
    expect(screen.getByRole('heading', { name: '야구, 이거 뭔데?' })).toBeInTheDocument()
    // 앞으로 가도 첫 질문이다
    await act(async () => navigate(1))
    await pass(0)
    expect(question(1)).toBeInTheDocument()
    expect(pressed()).toEqual([])
  })

  it('결과에서 뒤로 가면 마지막 질문, 이어서 앞 질문, 첫 질문에서는 들어오기 전 화면으로 간다', async () => {
    server([ok({ questions: quiz(2, 2) })])
    await open(['/'])
    await click(quizButton()!)
    await toResult()
    await back()
    expect(question(2)).toBeInTheDocument()
    expect(pressed()).toEqual(['(임시) 선택지 2'])
    await back()
    expect(question(1)).toBeInTheDocument()
    await back()
    expect(screen.getByRole('heading', { name: '야구, 이거 뭔데?' })).toBeInTheDocument()
  })

  it('"← 이전 질문"에서 고른 답이 표시되고, 바꾸면 뒤 질문의 답은 남고 바뀐 답을 보낸다', async () => {
    const { sent } = server([ok({ questions: quiz(2, 2, 2) })])
    await open()
    expect(screen.queryByRole('button', { name: '← 이전 질문' })).not.toBeInTheDocument()
    await pick('(임시) 선택지 1')
    await pick('(임시) 선택지 2')
    await pick('← 이전 질문')
    await pick('← 이전 질문')
    expect(question(1)).toBeInTheDocument()
    expect(pressed()).toEqual(['(임시) 선택지 1'])
    await pick(NEUTRAL)
    expect(question(2)).toBeInTheDocument()
    expect(pressed()).toEqual(['(임시) 선택지 2'])
    await pick('(임시) 선택지 2')
    await pick('(임시) 선택지 1')
    expect(sent).toEqual([
      [{ questionNo: 1, choiceNo: 3 }, { questionNo: 2, choiceNo: 2 }, { questionNo: 3, choiceNo: 1 }],
    ])
  })

  it('결과에서 뒤로 가 답을 바꾸면 뜸 들이기부터 다시 하고 새 결과가 나온다', async () => {
    server([ok({ questions: quiz(2, 2) })], [ok({ teams: TEAMS }), ok({ teams: [TEAMS[1]] })])
    await open()
    await toResult()
    await back()
    await pick('(임시) 선택지 1')
    expect(screen.getByText(WAITING)).toBeInTheDocument()
    await pass(2000)
    expect(screen.queryByText('NC 다이노스')).not.toBeInTheDocument()
    expect(screen.getByText('롯데 자이언츠')).toBeInTheDocument()
  })

  it('새로 고치면(기록만 남고 답이 사라지면) 첫 질문부터이고, 뒤로 가면 들어오기 전 화면이다', async () => {
    server([ok({ questions: quiz(2, 2) })])
    await open([
      '/',
      { pathname: '/team-quiz', key: 'a' },
      { pathname: '/team-quiz', key: 'b', state: { runId: 'a', step: 1 } },
      { pathname: '/team-quiz', key: 'c', state: { runId: 'a', step: 2 } },
    ])
    expect(question(1)).toBeInTheDocument()
    expect(pressed()).toEqual([])
    await back()
    expect(screen.getByRole('heading', { name: '야구, 이거 뭔데?' })).toBeInTheDocument()
  })

  it('팀 카드가 받은 순서대로 나오고 위는 팀 상세, 아래는 새 탭 유튜브 검색이다', async () => {
    server([ok({ questions: quiz(2, 2) })])
    await open()
    await toResult()
    const cards = within(screen.getByRole('region', { name: '결과' })).getAllByRole('listitem')
    expect(cards).toHaveLength(2)
    const [team, song] = within(cards[1]).getAllByRole('link')
    expect(team).toHaveTextContent('롯데 자이언츠')
    expect(team).toHaveTextContent('(임시) 이유 문장 둘. (임시) 색 이유 문장')
    expect(team).toHaveAttribute('href', '/teams/lotte')
    expect(song).toHaveTextContent('▶ 팀 응원가 유튜브에서 찾기 ↗')
    expect(song).toHaveAttribute('href', 'https://www.youtube.com/results?search_query=lotte')
    expect(song).toHaveAttribute('target', '_blank')
  })

  it.each([
    { name: '질문 1개', counts: [1] },
    { name: '질문 7개, 선택지 수가 제각각', counts: [1, 4, 2, 9, 3, 1, 5] },
  ])('AC-F2-16 받은 수만큼 그린다: $name', async ({ counts }) => {
    const { sent } = server([ok({ questions: quiz(...counts) })])
    await open()
    for (const [i, count] of counts.entries()) {
      expect(screen.getByText(`${counts.length}개 중 ${i + 1}번째`)).toBeInTheDocument()
      const choices = within(screen.getByRole('region', { name: `질문 ${i + 1}` })).getAllByRole('listitem')
      expect(choices).toHaveLength(count + 1)
      expect(choices.at(-1)).toHaveTextContent(NEUTRAL)
      await pick('(임시) 선택지 1')
    }
    await pass(2000)
    expect(resultTitle()).toBeInTheDocument()
    expect(sent[0]).toEqual(counts.map((_, i) => ({ questionNo: i + 1, choiceNo: 1 })))
  })
})

describe('응원팀 상태 화면 (F2, L1)', () => {
  it('질문을 못 불러오면 "다시 시도"로 다시 부른다', async () => {
    const { quizCalls } = server([fail(500), ok({ questions: quiz(1) })])
    await open()
    expect(screen.getByText('잠시 뒤에 다시 시도해 주세요')).toBeInTheDocument()
    await pick('다시 시도')
    expect(question(1)).toBeInTheDocument()
    expect(quizCalls()).toBe(2)
  })

  it('결과가 서버 오류면 2초를 기다리지 않고 알리고, "다시 시도"는 고른 답 그대로 다시 보낸다', async () => {
    const { sent } = server([ok({ questions: quiz(2, 2) })], [fail(500), ok({ teams: TEAMS })])
    await open()
    await pick('(임시) 선택지 1')
    await pick('(임시) 선택지 2')
    expect(screen.getByText('잠시 뒤에 다시 시도해 주세요')).toBeInTheDocument()
    await pick('다시 시도')
    expect(screen.getByText(WAITING)).toBeInTheDocument()
    await pass(2000)
    expect(resultTitle()).toBeInTheDocument()
    expect(sent).toHaveLength(2)
    expect(sent[1]).toEqual(sent[0])
  })

  it('인터넷이 끊겨 답을 받지 못해도 서버 오류와 같게 보인다', async () => {
    let cut: (reason: Error) => void = () => {}
    server([ok({ questions: quiz(1) })], [new Promise<Reply>((_, reject) => (cut = reject))])
    await open()
    await pick('(임시) 선택지 1')
    cut(new TypeError('Failed to fetch'))
    await pass(0)
    expect(screen.getByText('잠시 뒤에 다시 시도해 주세요')).toBeInTheDocument()
  })

  it('400이면 "답을 다시 골라 주세요"이고, "첫 질문으로"는 답을 지우고 질문을 새로 받는다', async () => {
    const { quizCalls } = server([ok({ questions: quiz(2, 2) }), ok({ questions: quiz(3) })], [fail(400)])
    await open()
    await pick('(임시) 선택지 1')
    await pick('(임시) 선택지 2')
    expect(screen.getByText('답을 다시 골라 주세요')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: '다시 시도' })).not.toBeInTheDocument()
    await pick('첫 질문으로')
    expect(quizCalls()).toBe(2)
    expect(screen.getByText('1개 중 1번째')).toBeInTheDocument()
    expect(pressed()).toEqual([])
  })

  it('AC-F2-06 모두 "상관없어요"면 팀 대신 안내, "팀 둘러보기"(팀 순위), "다시 하기"가 나온다', async () => {
    server([ok({ questions: quiz(2, 2) })], [ok({ teams: [] })])
    await open()
    await pick(NEUTRAL)
    await pick(NEUTRAL)
    await pass(2000)
    expect(screen.getByText(/아직은 다 좋은가 봐요\..*팀을 한번 둘러볼까요\?/)).toBeInTheDocument()
    expect(resultTitle()).not.toBeInTheDocument()
    expect(screen.getByRole('link', { name: '팀 둘러보기' })).toHaveAttribute('href', '/standings')
    await pick('다시 하기')
    expect(question(1)).toBeInTheDocument()
  })
})

describe('응원팀 들어오는 버튼과 감추기 (F2, L1)', () => {
  afterEach(() => vi.unstubAllEnvs())

  it('AC-F2-17 닫힌 배포본에는 버튼이 없고, 주소로 들어오면 없는 화면이 나온다', async () => {
    vi.stubEnv('DEV', false)
    const { quizCalls } = server([ok({ questions: quiz(1) })])
    const { unmount } = await open(['/'])
    expect(quizButton()).not.toBeInTheDocument()
    unmount()
    await open(['/team-quiz'])
    expect(screen.getByText('찾을 수 없어요')).toBeInTheDocument()
    expect(screen.queryByText(NOTICE)).not.toBeInTheDocument()
    expect(quizButton()).not.toBeInTheDocument()
    expect(screen.queryByRole('link', { name: '홈으로' })).not.toBeInTheDocument()
    expect(quizCalls()).toBe(0)
  })

  it('AC-F2-17 여는 값을 열면 배포본에도 버튼과 화면이 있다', async () => {
    vi.stubEnv('DEV', false)
    gate.open = true
    server([ok({ questions: quiz(1) })])
    await open(['/'])
    await click(quizButton()!)
    expect(question(1)).toBeInTheDocument()
  })

  it('AC-F2-17 닫혀 있어도 개발 서버에서는 보인다', async () => {
    server([ok({ questions: quiz(1) })])
    await open(['/'])
    await click(quizButton()!)
    expect(question(1)).toBeInTheDocument()
  })

  it('D-132 버튼은 홈에서 채우고 다른 화면에서 테두리만, 질문·결과 화면에서는 숨긴다', async () => {
    server([ok({ questions: quiz(1) })])
    const { unmount } = await open(['/'])
    expect(within(quizButton()!).getByText('내 응원팀은?')).toHaveClass('bg-primary')
    unmount()
    const other = await open(['/teams/nc'])
    expect(within(quizButton()!).getByText('내 응원팀은?')).not.toHaveClass('bg-primary')
    other.unmount()
    await open()
    expect(quizButton()).not.toBeInTheDocument()
    expect(screen.getByRole('link', { name: '홈으로' })).toHaveAttribute('href', '/')
    await pick('(임시) 선택지 1')
    await pass(2000)
    expect(resultTitle()).toBeInTheDocument()
    expect(quizButton()).not.toBeInTheDocument()
  })
})
