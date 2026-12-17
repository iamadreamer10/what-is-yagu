import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../App'
import type { Standings, StandingRow } from '../api/standings'

// L1: 화면만. 서버 응답은 가짜로 막는다 (진짜 서버와는 백엔드 L3 테스트가 맞춘다).

function row(rank: number, code: string, short: string, over: Partial<StandingRow> = {}): StandingRow {
  return {
    rank,
    team: { code, shortName: short, fullName: `${short} 팀`, mainColor: '빨강' },
    games: 144,
    wins: 90 - rank,
    losses: 50 + rank,
    draws: 4,
    winPct: 0.647,
    gamesBehind: rank - 1,
    streak: '3승',
    teamAvg: 0.275,
    teamEra: 4.1,
    koreanSeriesWinner: false,
    ...over,
  }
}

function standings(over: Partial<Standings> = {}): Standings {
  return {
    season: 2026,
    asOf: '2026-10-12',
    final: true,
    teams: [row(1, 'kt', 'KT'), row(2, 'samsung', '삼성', { koreanSeriesWinner: true }), row(3, 'lg', 'LG')],
    ...over,
  }
}

function respond(status: number, body: unknown) {
  return Promise.resolve({ ok: status >= 200 && status < 300, status, json: () => Promise.resolve(body) })
}

function renderStandings() {
  return render(
    <MemoryRouter initialEntries={['/standings']}>
      <App />
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

describe('팀 순위 화면 (F1, L1)', () => {
  it('AC-F1-01 순위 순서대로 팀 이름과 승-패-무, 승률, 게임차가 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    renderStandings()

    const items = await screen.findAllByRole('listitem')
    expect(items).toHaveLength(3)
    expect(within(items[0]).getByText('KT')).toBeInTheDocument()
    expect(within(items[0]).getByText('89-51-4')).toBeInTheDocument()
    expect(within(items[0]).getByText('0.647')).toBeInTheDocument()
    expect(within(items[0]).getByText('0.0')).toBeInTheDocument()
    expect(within(items[2]).getByText('LG')).toBeInTheDocument()
  })

  it('AC-F1-27 줄을 누르면 팀 상세로 간다는 안내와 줄마다 › 표시가 있다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    renderStandings()

    expect(await screen.findByText('팀을 누르면 팀 소개를 볼 수 있어요')).toBeInTheDocument()
    const items = screen.getAllByRole('listitem')
    for (const item of items) {
      expect(within(item).getByText('›')).toBeInTheDocument()
    }
    expect(within(items[0]).getByRole('link', { name: 'KT 팀 상세' })).toHaveAttribute('href', '/teams/kt')
  })

  it('AC-F1-02 한국시리즈 우승팀 줄에만 "우승" 표시가 붙는다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    renderStandings()

    const items = await screen.findAllByRole('listitem')
    expect(within(items[0]).queryByText('우승')).not.toBeInTheDocument()
    expect(within(items[1]).getByText('우승')).toBeInTheDocument()
    expect(screen.getAllByText('우승')).toHaveLength(1)
  })

  it('AC-F1-18 끝난 시즌은 "시즌 최종 기록", 진행 중이면 기준 날짜를 보여 준다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    const { unmount } = renderStandings()
    expect(await screen.findByText('2026 시즌 최종 기록')).toBeInTheDocument()
    unmount()

    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings({ final: false, asOf: '2026-07-01' }))))
    renderStandings()
    expect(await screen.findByText('2026-07-01 기준')).toBeInTheDocument()
  })

  it('AC-F1-01 "더 보기"를 누르면 연속·팀 타율·팀 평균자책점이 나오고 다시 누르면 접힌다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    renderStandings()
    await screen.findAllByRole('listitem')
    expect(screen.queryByText('팀 타율')).not.toBeInTheDocument()

    const user = userEvent.setup()
    await user.click(screen.getByRole('button', { name: '더 보기 +' }))
    expect(screen.getAllByText('팀 타율')).toHaveLength(3)
    expect(screen.getAllByText('0.275')).toHaveLength(3)

    await user.click(screen.getByRole('button', { name: '접기 −' }))
    expect(screen.queryByText('팀 타율')).not.toBeInTheDocument()
  })

  it('실시간은 KBO 링크가 새 탭으로 열린다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    renderStandings()
    const kbo = await screen.findByRole('link', { name: /실시간은 KBO/ })
    expect(kbo).toHaveAttribute('target', '_blank')
    expect(kbo).toHaveAttribute('rel', expect.stringContaining('noopener'))
  })

  it('#71-AC2 순위표 화면에는 리그 운영으로 가는 링크가 아래 탭 말고는 없다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    renderStandings()
    await screen.findByRole('link', { name: /실시간은 KBO/ })
    expect(screen.queryByRole('link', { name: '가을야구 알아보기' })).not.toBeInTheDocument()
    const toLeague = screen.getAllByRole('link').filter((a) => a.getAttribute('href') === '/league')
    expect(toLeague.map((a) => a.textContent)).toEqual(['리그 운영'])
  })

  it('AC-F1-16 서버가 실패하면 안내와 다시 시도가 나오고, 누르면 다시 불러온다', async () => {
    const fetchMock = vi
      .fn()
      .mockImplementationOnce(() => respond(500, { code: 'INTERNAL_ERROR', message: 'x', traceId: 't' }))
      .mockImplementation(() => respond(200, standings()))
    vi.stubGlobal('fetch', fetchMock)
    renderStandings()

    expect(await screen.findByText('잠시 뒤에 다시 시도해 주세요')).toBeInTheDocument()
    await userEvent.setup().click(screen.getByRole('button', { name: '다시 시도' }))
    expect(await screen.findAllByRole('listitem')).toHaveLength(3)
  })

  it('팀·선수 안의 두 칸으로 팀 순위와 선수 TOP 5를 오간다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    renderStandings()
    await screen.findAllByRole('listitem')
    const sub = screen.getByRole('navigation', { name: '팀·선수' })
    expect(within(sub).getByRole('link', { name: '팀 순위' })).toHaveAttribute('aria-current', 'page')
    expect(within(sub).getByRole('link', { name: '선수 TOP 5' })).toHaveAttribute('href', '/top5')
  })
})
