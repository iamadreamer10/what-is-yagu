import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../App'
import type { DocSummary } from '../api/docs'

// L1: 화면만. 서버 응답은 가짜로 막는다 (display_order 정렬은 서버 몫이고 백엔드 L3 DocApiTest가 맞춘다).

const docs: DocSummary[] = [
  { slug: 'season', title: '정규시즌 144경기', kind: 'LEAGUE', who: [] },
  { slug: 'postseason', title: '가을야구', kind: 'LEAGUE', who: [] },
  { slug: 'korean-series', title: '한국시리즈', kind: 'LEAGUE', who: [] },
]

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

describe('리그 운영 목록 (#71)', () => {
  it('#71-AC1 리그 운영 문서를 서버가 준 순서(display_order)대로 보이고, 누르면 문서 상세로 간다', async () => {
    const fetchMock = vi.fn(() => respond(200, { docs }))
    vi.stubGlobal('fetch', fetchMock)
    renderAt('/league')
    const link = await screen.findByRole('link', { name: /가을야구/ })
    expect(link).toHaveAttribute('href', '/docs/postseason')
    const titles = screen.getAllByRole('listitem').map((li) => li.textContent)
    expect(titles).toHaveLength(3)
    expect(titles[0]).toContain('정규시즌 144경기')
    expect(titles[1]).toContain('가을야구')
    expect(titles[2]).toContain('한국시리즈')
    expect(fetchMock).toHaveBeenCalledWith('/api/docs?kind=LEAGUE', expect.anything())
  })

  it('#71-AC1 "누가" 칩은 두지 않는다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, { docs })))
    renderAt('/league')
    await screen.findByRole('link', { name: /가을야구/ })
    expect(screen.queryByRole('group', { name: '누가' })).not.toBeInTheDocument()
    expect(screen.queryByText('준비 중이에요')).not.toBeInTheDocument()
  })

  it('#71-AC1 문서가 없으면 아직 없다고 알린다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, { docs: [] })))
    renderAt('/league')
    expect(await screen.findByText('리그 운영 문서는 아직 없어요')).toBeInTheDocument()
  })

  it('#71-AC1 서버 오류면 다시 시도 버튼을 보이고, 누르면 다시 불러온다', async () => {
    const fetchMock = vi
      .fn()
      .mockImplementationOnce(() => respond(500, { traceId: 't' }))
      .mockImplementation(() => respond(200, { docs }))
    vi.stubGlobal('fetch', fetchMock)
    renderAt('/league')
    await userEvent.click(await screen.findByRole('button', { name: '다시 시도' }))
    expect(await screen.findByRole('link', { name: /한국시리즈/ })).toBeInTheDocument()
  })
})
