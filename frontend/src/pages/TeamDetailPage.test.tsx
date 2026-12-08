import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../App'
import type { TeamDetail } from '../api/teams'

// L1: 화면만. 서버 응답은 가짜로 막는다 (진짜 서버와는 백엔드 L3 TeamApiTest가 맞춘다).

function team(over: Partial<TeamDetail> = {}): TeamDetail {
  return {
    code: 'samsung',
    shortName: '삼성',
    fullName: '삼성 라이온즈',
    city: '대구',
    mainColor: '파랑',
    officialSiteUrl: 'https://www.samsunglions.com',
    championships: {
      count: 2,
      years: [
        { year: 1985, nameThen: '삼성 라이온즈', note: '당시 제도상 우승' },
        { year: 2026, nameThen: '삼성 라이온즈', note: null },
      ],
    },
    standing: {
      season: 2026,
      asOf: '2026-10-12',
      final: true,
      row: {
        rank: 2,
        team: { code: 'samsung', shortName: '삼성', fullName: '삼성 라이온즈', mainColor: '파랑' },
        games: 144, wins: 83, losses: 58, draws: 3, winPct: 0.589, gamesBehind: 8, streak: '4패',
        teamAvg: 0.273, teamEra: 4.31, koreanSeriesWinner: true,
      },
    },
    featuredPlayers: {
      season: 2026,
      players: [
        { name: '원태인', positionGroup: 'PITCHER', fact: '2024 공동 다승왕', searchUrl: 'https://search.naver.com/a', cheerSongSearchUrl: null },
        { name: '강민호', positionGroup: 'BATTER', fact: 'KBO 최초 네 번째 FA 계약', searchUrl: 'https://search.naver.com/b', cheerSongSearchUrl: 'https://www.youtube.com/results?search_query=b' },
        { name: '최형우', positionGroup: 'BATTER', fact: '2026 올스타 베스트', searchUrl: 'https://search.naver.com/c', cheerSongSearchUrl: 'https://www.youtube.com/results?search_query=c' },
      ],
    },
    notes: [],
    topPlayers: [
      { name: '김재윤', searchUrl: 'https://search.naver.com/d', records: [{ stat: 'sv', statName: '세이브', rank: 1, valueText: '35' }] },
    ],
    cheerSong: { title: '엘도라도', youtubeSearchUrl: 'https://www.youtube.com/results?search_query=x' },
    stadium: {
      name: '대구삼성라이온즈파크', note: null, sharedWith: [], openedYear: null, capacity: null, roof: null,
      latitude: 35.8411, longitude: 128.6815, mapUrl: 'https://map.kakao.com/link/map/x,35.8411,128.6815', foodSearchUrl: 'https://search.naver.com/y',
    },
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

describe('팀 상세 화면 (F1, L1)', () => {
  it('머리에 정식 이름, 연고지, 공식 사이트 새 탭 링크가 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, team())))
    renderAt('/teams/samsung')
    expect(await screen.findByRole('heading', { name: '삼성 라이온즈' })).toBeInTheDocument()
    expect(screen.getByText('대구')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: '공식 사이트 ↗' })).toHaveAttribute('target', '_blank')
  })

  it('AC-F1-03 우승 횟수와 연도가 나오고, 우승이 없으면 "아직 우승이 없어요"', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, team())))
    const { unmount } = renderAt('/teams/samsung')
    expect(await screen.findByText('한국시리즈 2회')).toBeInTheDocument()
    expect(screen.getByText('1985')).toBeInTheDocument()
    unmount()

    vi.stubGlobal('fetch', vi.fn(() => respond(200, team({ championships: { count: 0, years: [] } }))))
    renderAt('/teams/kiwoom')
    expect(await screen.findByText('아직 우승이 없어요')).toBeInTheDocument()
  })

  it('AC-F1-23 최근 시즌 성적이 시즌 표시와 함께 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, team())))
    renderAt('/teams/samsung')
    const box = await screen.findByRole('region', { name: '최근 시즌 성적' })
    expect(within(box).getByText('2026 시즌 최종 기록')).toBeInTheDocument()
    expect(within(box).getByText('2위')).toBeInTheDocument()
    expect(within(box).getByText('83-58-3')).toBeInTheDocument()
    expect(within(box).getByText('0.589')).toBeInTheDocument()
    expect(within(box).getByText('4.31')).toBeInTheDocument()
  })

  it('AC-F1-04 대표 선수 3명이 받은 순서대로 투수·타자와 사실 한 줄, 네이버 검색 링크로 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, team())))
    renderAt('/teams/samsung')
    const box = await screen.findByRole('region', { name: '대표 선수' })
    const items = within(box).getAllByRole('listitem')
    expect(items.map((li) => within(li).getByRole('link', { name: /네이버 검색/ }).textContent)).toEqual(['원태인 ↗', '강민호 ↗', '최형우 ↗'])
    expect(within(items[0]).getByText('투수')).toBeInTheDocument()
    expect(within(items[0]).getByText('2024 공동 다승왕')).toBeInTheDocument()
    expect(within(items[0]).getByRole('link', { name: /네이버 검색/ })).toHaveAttribute('target', '_blank')
  })

  it('AC-F1-25 특이사항은 있을 때만 칸이 보인다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, team())))
    const { unmount } = renderAt('/teams/samsung')
    await screen.findByRole('region', { name: '대표 선수' })
    expect(screen.queryByRole('region', { name: '팀 특이사항' })).not.toBeInTheDocument()
    unmount()

    vi.stubGlobal('fetch', vi.fn(() => respond(200, team({ notes: ['2027 시즌부터 구자욱 합류'] }))))
    renderAt('/teams/ssg')
    const box = await screen.findByRole('region', { name: '팀 특이사항' })
    expect(within(box).getByText('2027 시즌부터 구자욱 합류')).toBeInTheDocument()
  })

  it('AC-F1-22 TOP 5에 든 선수가 부문·순위·값과 함께 나오고 그 부문 TOP 5로 이어진다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, team())))
    renderAt('/teams/samsung')
    const box = await screen.findByRole('region', { name: '2026 TOP 5에 든 선수' })
    expect(within(box).getByRole('link', { name: /세이브 1위/ })).toHaveAttribute('href', '/top5?stat=sv')
  })

  it('AC-F1-05 팀 응원가 제목과 유튜브 검색 링크가 새 탭으로 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, team())))
    renderAt('/teams/samsung')
    const box = await screen.findByRole('region', { name: '응원가' })
    expect(within(box).getByText('「엘도라도」')).toBeInTheDocument()
    const link = within(box).getByRole('link', { name: /유튜브에서 듣기/ })
    expect(link).toHaveAttribute('href', 'https://www.youtube.com/results?search_query=x')
    expect(link).toHaveAttribute('target', '_blank')
  })

  it('AC-F1-05 곡을 아직 안 고른 팀은 "준비 중" 대신 팀 응원가 검색 링크', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, team({ cheerSong: { title: null, youtubeSearchUrl: 'https://www.youtube.com/results?search_query=y' } }))))
    renderAt('/teams/samsung')
    const box = await screen.findByRole('region', { name: '응원가' })
    expect(within(box).getByRole('link', { name: /팀 응원가 유튜브에서 찾기/ })).toHaveAttribute('href', 'https://www.youtube.com/results?search_query=y')
    expect(within(box).queryByText('준비 중')).not.toBeInTheDocument()
  })

  it('AC-F1-26 대표 선수 중 타자만 응원가 링크가 있다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, team())))
    renderAt('/teams/samsung')
    await screen.findByRole('region', { name: '대표 선수' })
    expect(screen.queryByRole('link', { name: '원태인 응원가 유튜브 검색 (새 탭)' })).not.toBeInTheDocument()
    expect(screen.getByRole('link', { name: '강민호 응원가 유튜브 검색 (새 탭)' })).toHaveAttribute('href', 'https://www.youtube.com/results?search_query=b')
  })

  it('AC-F1-17 구장 사실이 없으면 "준비 중", 대표 선수가 없어도 "준비 중"', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, team({ featuredPlayers: { season: null, players: [] } }))))
    renderAt('/teams/samsung')
    expect(within(await screen.findByRole('region', { name: '대표 선수' })).getByText('준비 중')).toBeInTheDocument()
    expect(within(screen.getByRole('region', { name: '홈구장' })).getAllByText('준비 중')).toHaveLength(3)
  })

  it('AC-F1-06 구장 지도·먹거리 링크가 새 탭으로 열린다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, team())))
    renderAt('/teams/samsung')
    const map = await screen.findByRole('link', { name: '지도에서 보기 ↗' })
    expect(map).toHaveAttribute('href', 'https://map.kakao.com/link/map/x,35.8411,128.6815')
    expect(map).toHaveAttribute('target', '_blank')
    expect(screen.getByRole('link', { name: '먹거리 찾아보기 ↗' })).toHaveAttribute('href', 'https://search.naver.com/y')
  })

  it('AC-F1-28 지도 키가 없으면 지도 칸 없이 링크만 남는다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, team())))
    renderAt('/teams/samsung')
    const box = await screen.findByRole('region', { name: '홈구장' })
    expect(within(box).queryByRole('region', { name: /위치 지도/ })).not.toBeInTheDocument()
    expect(within(box).getByRole('link', { name: '지도에서 보기 ↗' })).toBeInTheDocument()
    expect(document.querySelector('script[src*="dapi.kakao.com"]')).toBeNull()
  })

  it('AC-F1-07 같은 구장을 쓰는 팀이 나오고 그 팀 상세로 이어진다', async () => {
    const lg = team({
      code: 'lg', fullName: 'LG 트윈스',
      stadium: { ...team().stadium, name: '잠실 종합운동장 주경기장 (임시)', sharedWith: [{ code: 'doosan', shortName: '두산', fullName: '두산 베어스', mainColor: '남색' }] },
    })
    vi.stubGlobal('fetch', vi.fn(() => respond(200, lg)))
    renderAt('/teams/lg')
    expect(await screen.findByRole('link', { name: '두산' })).toHaveAttribute('href', '/teams/doosan')
  })

  it('AC-F1-16 없는 팀이면 "찾을 수 없어요"와 팀 순위로 돌아가기', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(404, { code: 'NOT_FOUND', message: 'x', traceId: 't' })))
    renderAt('/teams/xyz')
    expect(await screen.findByText('찾을 수 없어요')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: '팀 순위로 돌아가기' })).toHaveAttribute('href', '/standings')
  })

  it('D-089 ← 는 브라우저 기록이 아니라 상위 화면(팀 순위)으로 간다', async () => {
    const fetchMock = vi.fn((url: string) =>
      url === '/api/standings'
        ? respond(200, { season: 2026, asOf: '2026-10-12', final: true, teams: [team().standing!.row] })
        : respond(200, team()),
    )
    vi.stubGlobal('fetch', fetchMock)
    // 다른 팀 상세에서 같이 쓰는 팀 링크로 들어온 경우
    renderAt('/teams/samsung')
    const up = await screen.findByRole('link', { name: '팀 순위로' })
    expect(up).toHaveAttribute('href', '/standings')
    await userEvent.setup().click(up)
    expect(await screen.findByRole('link', { name: '삼성 팀 상세' })).toBeInTheDocument()
  })

  it('D-089 아래 탭으로 바로 가는 화면에는 ← 가 없다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, { season: 2026, asOf: '2026-10-12', final: true, teams: [] })))
    renderAt('/standings')
    await screen.findByText('2026 시즌 최종 기록')
    expect(screen.queryByText('←')).not.toBeInTheDocument()
  })

  it('순위표에서 팀을 누르면 그 팀 상세로 간다', async () => {
    const fetchMock = vi.fn((url: string) =>
      url === '/api/standings'
        ? respond(200, { season: 2026, asOf: '2026-10-12', final: true, teams: [team().standing!.row] })
        : respond(200, team()),
    )
    vi.stubGlobal('fetch', fetchMock)
    renderAt('/standings')
    await userEvent.setup().click(await screen.findByRole('link', { name: '삼성 팀 상세' }))
    expect(await screen.findByRole('heading', { name: '삼성 라이온즈' })).toBeInTheDocument()
    expect(fetchMock).toHaveBeenCalledWith('/api/teams/samsung', expect.anything())
  })
})
