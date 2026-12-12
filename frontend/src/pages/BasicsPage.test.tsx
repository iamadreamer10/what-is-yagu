import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../App'
import type { DocSummary } from '../api/docs'

// L1: 화면만. 서버 응답은 가짜로 막는다 (진짜 서버와는 백엔드 L3 DocApiTest가 맞춘다).

const docs: DocSummary[] = [
  { slug: 'strike-ball', title: '스트라이크와 볼', kind: 'BASICS', who: ['PITCHER', 'BATTER'] },
  { slug: 'stolen-base', title: '도루', kind: 'BASICS', who: ['RUNNER'] },
]

function respond(status: number, body: unknown) {
  return Promise.resolve({ ok: status >= 200 && status < 300, status, json: () => Promise.resolve(body) })
}

/** 서버처럼 ?who= 로 거른다. 부른 주소는 fetch 목으로 확인한다. */
function stubDocs() {
  const fetchMock = vi.fn((url: string) => {
    const who = new URL(url, 'http://x').searchParams.get('who')
    return respond(200, { docs: who ? docs.filter((d) => d.who.includes(who as never)) : docs })
  })
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

function renderAt(path: string) {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <App />
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

describe('야구 기본 목록', () => {
  it('AC-F1-13 문서 제목이 목록 순서대로 나오고 누르면 문서로 간다', async () => {
    stubDocs()
    renderAt('/basics')
    const link = await screen.findByRole('link', { name: /스트라이크와 볼/ })
    expect(link).toHaveAttribute('href', '/docs/strike-ball')
    const titles = screen.getAllByRole('listitem').map((li) => li.textContent)
    expect(titles[0]).toContain('스트라이크와 볼')
    expect(titles[1]).toContain('도루')
  })

  it('AC-F1-13 누가 칩을 고르면 그 꼬리표로 거르고 칩이 눌린 채로 남는다', async () => {
    const fetchMock = stubDocs()
    renderAt('/basics')
    await screen.findByRole('link', { name: /스트라이크와 볼/ })
    await userEvent.click(screen.getByRole('button', { name: '주자' }))
    expect(await screen.findByRole('link', { name: /도루/ })).toBeInTheDocument()
    expect(screen.queryByRole('link', { name: /스트라이크와 볼/ })).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: '주자' })).toHaveAttribute('aria-pressed', 'true')
    expect(fetchMock).toHaveBeenLastCalledWith('/api/docs?kind=BASICS&who=RUNNER', expect.anything())
  })

  it('AC-F1-13 주소의 ?who= 로 들어오면 그 칩으로 시작한다', async () => {
    stubDocs()
    renderAt('/basics?who=PITCHER')
    expect(await screen.findByRole('link', { name: /스트라이크와 볼/ })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: '투수' })).toHaveAttribute('aria-pressed', 'true')
  })

  it('거른 문서가 없으면 아직 없다고 알린다', async () => {
    stubDocs()
    renderAt('/basics?who=STANDS')
    expect(await screen.findByText('이 꼬리표의 문서는 아직 없어요')).toBeInTheDocument()
  })

  it('서버 오류면 다시 시도 버튼을 보인다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(500, { traceId: 't' })))
    renderAt('/basics')
    expect(await screen.findByRole('button', { name: '다시 시도' })).toBeInTheDocument()
  })
})
