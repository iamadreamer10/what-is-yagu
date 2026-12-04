import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../App'
import type { Leaderboard, LeaderRow } from '../api/leaderboard'

// L1: 화면만. 서버 응답은 가짜로 막는다 (진짜 서버와는 백엔드 L3 테스트가 맞춘다).

function row(rank: number, name: string, teamCode: string, short: string, valueText: string, guide = null as LeaderRow['guide']): LeaderRow {
  return {
    rank,
    name,
    team: { code: teamCode, shortName: short, fullName: `${short} 팀`, mainColor: '빨강' },
    value: Number(valueText) || 0,
    valueText,
    guide,
    searchUrl: `https://search.naver.com/search.naver?query=${encodeURIComponent(name)}`,
  }
}

function board(over: Partial<Leaderboard> = {}): Leaderboard {
  return {
    season: 2026,
    asOf: '2026-10-12',
    final: true,
    stat: 'hr',
    statName: '홈런',
    group: 'BATTER',
    players: [row(1, '김도영', 'kia', 'KIA', '45'), row(2, '힐리어드', 'kt', 'KT', '44')],
    ...over,
  }
}

function respond(status: number, body: unknown) {
  return Promise.resolve({ ok: status >= 200 && status < 300, status, json: () => Promise.resolve(body) })
}

function renderAt(path: string) {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <App />
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

describe('부문별 TOP 5 화면 (F1, L1)', () => {
  it('AC-F1-08 순위 순으로 나오고 동률은 같은 순위 숫자로 모두 나온다', async () => {
    const tie = board({
      stat: 'w',
      statName: '승리',
      group: 'PITCHER',
      players: [row(1, '고영표', 'kt', 'KT', '15'), row(1, '임찬규', 'lg', 'LG', '15'), row(3, '최민석', 'doosan', '두산', '14')],
    })
    vi.stubGlobal('fetch', vi.fn(() => respond(200, tie)))
    renderAt('/top5?stat=w')

    const items = await screen.findAllByRole('listitem')
    expect(items).toHaveLength(3)
    expect(within(items[0]).getByText('1')).toBeInTheDocument()
    expect(within(items[1]).getByText('1')).toBeInTheDocument()
    expect(within(items[2]).getByText('3')).toBeInTheDocument()
    expect(within(items[1]).getByText(/임찬규/)).toBeInTheDocument()
  })

  it('AC-F1-11 선수 이름은 네이버 검색 링크이고 새 탭으로 열리며 ↗가 붙는다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, board())))
    renderAt('/top5')

    const link = await screen.findByRole('link', { name: /김도영 네이버 검색/ })
    expect(link).toHaveTextContent('김도영 ↗')
    expect(link).toHaveAttribute('target', '_blank')
    expect(link).toHaveAttribute('rel', expect.stringContaining('noopener'))
    expect(link.getAttribute('href')).toContain('search.naver.com')
  })

  it('AC-F1-18 시즌이 끝났으면 "시즌 최종 기록", 아니면 기준 날짜를 보여 준다', async () => {
    const fetchMock = vi.fn()
    fetchMock.mockReturnValueOnce(respond(200, board()))
    vi.stubGlobal('fetch', fetchMock)
    const { unmount } = renderAt('/top5')
    expect(await screen.findByText('2026 시즌 최종 기록')).toBeInTheDocument()
    unmount()

    fetchMock.mockReturnValueOnce(respond(200, board({ final: false, asOf: '2027-07-01' })))
    renderAt('/top5')
    expect(await screen.findByText('2027-07-01 기준')).toBeInTheDocument()
  })

  it('AC-F1-17 기준표가 없으면 등급 칸에 "기준표 준비 중"이 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, board())))
    renderAt('/top5')
    expect(await screen.findAllByText('기준표 준비 중')).toHaveLength(2)
  })

  it('AC-F1-09 기준표가 있으면 등급과 한 줄 표현이 나온다', async () => {
    const withGuide = board({ players: [row(1, '김도영', 'kia', 'KIA', '45', { grade: 1, label: '리그 최상위 거포' })] })
    vi.stubGlobal('fetch', vi.fn(() => respond(200, withGuide)))
    renderAt('/top5')
    expect(await screen.findByText('1등급')).toBeInTheDocument()
    expect(screen.getByText(/리그 최상위 거포/)).toBeInTheDocument()
  })

  it('고른 부문은 주소에 남고, 칩을 누르면 그 부문을 부른다', async () => {
    const fetchMock = vi.fn(() => respond(200, board()))
    vi.stubGlobal('fetch', fetchMock)
    renderAt('/top5?stat=hr')
    await screen.findAllByRole('listitem')
    expect(fetchMock).toHaveBeenLastCalledWith('/api/leaderboards/hr', expect.anything())
    expect(screen.getByRole('button', { name: '홈런' })).toHaveAttribute('aria-pressed', 'true')

    await userEvent.click(screen.getByRole('button', { name: '타점' }))
    await waitFor(() => expect(fetchMock).toHaveBeenLastCalledWith('/api/leaderboards/rbi', expect.anything()))
    expect(screen.getByRole('button', { name: '타점' })).toHaveAttribute('aria-pressed', 'true')
  })

  it('투수 탭을 누르면 투수 부문 칩이 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, board())))
    renderAt('/top5')
    await screen.findAllByRole('listitem')
    expect(screen.queryByRole('button', { name: '평균자책점' })).not.toBeInTheDocument()

    await userEvent.click(screen.getByRole('tab', { name: '투수' }))
    expect(await screen.findByRole('button', { name: '평균자책점' })).toBeInTheDocument()
  })

  it('AC-F1-16 서버가 404를 주면 "찾을 수 없어요"와 목록으로 돌아가기가 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(404, { code: 'NOT_FOUND', traceId: 'abc' })))
    renderAt('/top5')
    expect(await screen.findByText('찾을 수 없어요')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: '목록으로 돌아가기' })).toBeInTheDocument()
  })

  it('AC-F1-16 없는 부문 주소는 서버를 부르지 않고 "찾을 수 없어요"를 보여 준다', () => {
    const fetchMock = vi.fn()
    vi.stubGlobal('fetch', fetchMock)
    renderAt('/top5?stat=xyz')
    expect(screen.getByText('찾을 수 없어요')).toBeInTheDocument()
    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('서버가 500을 주면 "잠시 뒤에 다시 시도해 주세요"가 나오고 다시 시도하면 다시 부른다', async () => {
    const fetchMock = vi.fn()
    fetchMock.mockReturnValueOnce(respond(500, { code: 'INTERNAL_ERROR', traceId: 'abc' }))
    fetchMock.mockReturnValueOnce(respond(200, board()))
    vi.stubGlobal('fetch', fetchMock)
    renderAt('/top5')

    expect(await screen.findByText('잠시 뒤에 다시 시도해 주세요')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: '다시 시도' }))
    expect(await screen.findByRole('link', { name: /김도영/ })).toBeInTheDocument()
  })

  it('불러오는 동안 회색 틀을 보여 준다', () => {
    vi.stubGlobal('fetch', vi.fn(() => new Promise(() => {})))
    renderAt('/top5')
    expect(screen.getByRole('status', { name: '불러오는 중' })).toBeInTheDocument()
  })
})
