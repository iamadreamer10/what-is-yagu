import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../App'
import type { StandingRow, Standings } from '../api/standings'

// L1: 화면만. 서버 응답은 가짜로 막는다.

function row(rank: number, code: string, full: string): StandingRow {
  return {
    rank,
    team: { code, shortName: code, fullName: full, mainColor: '빨강' },
    games: 144, wins: 90 - rank, losses: 50 + rank, draws: 4,
    winPct: 0.65 - rank / 100, gamesBehind: rank - 1, streak: '1승', teamAvg: 0.27, teamEra: 4.1,
    koreanSeriesWinner: false,
  }
}

function standings(over: Partial<Standings> = {}): Standings {
  return {
    season: 2026, asOf: '2026-10-12', final: true,
    teams: [row(1, 'kt', 'KT 위즈'), row(2, 'samsung', '삼성 라이온즈'), row(3, 'kia', 'KIA 타이거즈'), row(4, 'lg', 'LG 트윈스')],
    ...over,
  }
}

function respond(status: number, body: unknown) {
  return Promise.resolve({ ok: status >= 200 && status < 300, status, json: () => Promise.resolve(body) })
}

function renderHome() {
  return render(
    <MemoryRouter initialEntries={['/']}>
      <App />
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

describe('홈 화면 (F1, L1)', () => {
  it('한 줄 소개와 네 묶음 카드가 나오고, 카드는 아래 탭과 같은 곳으로 간다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    renderHome()
    expect(screen.getByRole('heading', { name: '야구, 이거 뭔데?' })).toBeInTheDocument()
    expect(screen.getByText('처음 보는 사람을 위한 안내서')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: /야구 기본.*공 하나에 무슨 일이/ })).toHaveAttribute('href', '/basics')
    expect(screen.getByRole('link', { name: /리그 운영.*10개 팀, 144경기, 가을야구/ })).toHaveAttribute('href', '/league')
    expect(screen.getByRole('link', { name: /기록 읽는 법.*3할이 왜 대단해/ })).toHaveAttribute('href', '/guide')
    expect(screen.getByRole('link', { name: /팀·선수.*어느 팀이 뭐 하는 팀/ })).toHaveAttribute('href', '/standings')
    await screen.findByRole('region', { name: '순위 미리보기' })
  })

  it('AC-F1-18 순위 1~3위만 시즌 표시와 함께 나오고, 팀을 누르면 팀 상세로 간다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    renderHome()
    const box = await screen.findByRole('region', { name: '순위 미리보기' })
    expect(within(box).getByText('2026 시즌 최종 순위')).toBeInTheDocument()
    const items = within(box).getAllByRole('listitem')
    expect(items).toHaveLength(3)
    expect(within(items[0]).getByRole('link')).toHaveAttribute('href', '/teams/kt')
    expect(within(box).queryByText('LG 트윈스')).not.toBeInTheDocument()
    expect(within(box).getByRole('link', { name: '전체 순위 보기 →' })).toHaveAttribute('href', '/standings')
  })

  it('순위를 불러오지 못해도 홈의 나머지는 그대로 쓸 수 있다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(500, { code: 'INTERNAL_ERROR', message: 'x', traceId: 't' })))
    renderHome()
    await vi.waitFor(() => expect(screen.queryByRole('status')).not.toBeInTheDocument())
    expect(screen.queryByRole('region', { name: '순위 미리보기' })).not.toBeInTheDocument()
    expect(screen.getByRole('link', { name: /팀·선수.*어느 팀이/ })).toBeInTheDocument()
  })

  it('D-089 홈에는 ← 가 없다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    renderHome()
    await screen.findByRole('region', { name: '순위 미리보기' })
    expect(screen.queryByText('←')).not.toBeInTheDocument()
  })

  it('D-090 아래 탭 맨 앞에 홈이 있고, 홈에서만 켜진다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    const { unmount } = renderHome()
    const nav = screen.getByRole('navigation', { name: '주 메뉴' })
    const tabs = within(nav).getAllByRole('link')
    expect(tabs.map((a) => a.textContent)).toEqual(['홈', '야구 기본', '리그 운영', '기록 읽는 법', '팀·선수'])
    expect(tabs[0]).toHaveAttribute('aria-current', 'page')
    await screen.findByRole('region', { name: '순위 미리보기' })
    unmount()

    render(
      <MemoryRouter initialEntries={['/standings']}>
        <App />
      </MemoryRouter>,
    )
    const tabs2 = within(screen.getByRole('navigation', { name: '주 메뉴' })).getAllByRole('link')
    expect(tabs2[0]).not.toHaveAttribute('aria-current')
    await screen.findByText('2026 시즌 최종 기록')
  })

  it('D-090 아래 탭의 홈을 누르면 홈으로 오고, 화면을 옮기면 맨 위로 올라간다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    render(
      <MemoryRouter initialEntries={['/standings']}>
        <App />
      </MemoryRouter>,
    )
    await screen.findByText('2026 시즌 최종 기록')
    vi.mocked(window.scrollTo).mockClear()
    await userEvent.setup().click(within(screen.getByRole('navigation', { name: '주 메뉴' })).getByRole('link', { name: '홈' }))
    expect(await screen.findByRole('heading', { name: '야구, 이거 뭔데?' })).toBeInTheDocument()
    expect(window.scrollTo).toHaveBeenCalledWith(0, 0)
  })

  it('맨 위 서비스 이름을 누르면 다른 화면에서도 홈으로 온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, standings())))
    render(
      <MemoryRouter initialEntries={['/standings']}>
        <App />
      </MemoryRouter>,
    )
    await screen.findByText('2026 시즌 최종 기록')
    await userEvent.setup().click(screen.getByRole('link', { name: '야구!게뭔데' }))
    expect(await screen.findByRole('heading', { name: '야구, 이거 뭔데?' })).toBeInTheDocument()
  })
})
