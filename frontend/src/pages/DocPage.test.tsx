import { fireEvent, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../App'
import type { DocDetail } from '../api/docs'

// L1: 화면만. 서버 응답은 가짜로 막는다 (진짜 서버와는 백엔드 L3 DocApiTest가 맞춘다).

const full: DocDetail = {
  slug: 'strike-ball',
  title: '스트라이크와 볼',
  kind: 'BASICS',
  definition: '공이 **스트라이크 존**을 지나면 스트라이크.',
  explanation: '- **헛스윙**: 휘둘러서 못 맞히면 스트라이크.\n- **파울**: 스트라이크로 센다.',
  meme: '"공을 네모 안에 넣어"',
  memeVideo: { videoId: 'mJUuPic6N7k', title: '네모 안에 오는 것만', vertical: true },
  sceneVideo: { videoId: '41KA1anIpZA', title: '장면 모음', vertical: false },
  diagram: { url: '/images/positions.svg', alt: '위에서 본 야구장' },
  who: ['PITCHER', 'BATTER'],
  emotions: ['TENSE'],
  related: [{ slug: 'walk', title: '볼넷' }],
  statLinks: [{ stat: 'sv', label: '세이브' }],
}

const bare: DocDetail = {
  ...full,
  slug: 'hit',
  title: '안타',
  meme: null,
  memeVideo: null,
  sceneVideo: null,
  diagram: null,
  emotions: [],
  related: [],
  statLinks: [],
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

describe('문서 상세', () => {
  it('AC-F1-14 정의와 풀이가 굵게·목록으로 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, full)))
    renderAt('/docs/strike-ball')
    expect(await screen.findByRole('heading', { name: '스트라이크와 볼' })).toBeInTheDocument()
    expect(screen.getByText('스트라이크 존').tagName).toBe('STRONG')
    expect(screen.getByText('헛스윙').closest('li')).toHaveTextContent('헛스윙: 휘둘러서 못 맞히면 스트라이크.')
  })

  it('AC-F1-14 그림·장면 영상·밈과 밈 영상이 있으면 보인다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, full)))
    renderAt('/docs/strike-ball')
    expect(await screen.findByRole('img', { name: '위에서 본 야구장' })).toHaveAttribute('src', '/images/positions.svg')
    expect(screen.getByRole('region', { name: '밈' })).toHaveTextContent('"공을 네모 안에 넣어"')
    expect(screen.getByRole('button', { name: '재생: 네모 안에 오는 것만' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: '재생: 장면 모음' })).toBeInTheDocument()
    const meme = screen.getByRole('link', { name: /네모 안에 오는 것만/ })
    expect(meme).toHaveAttribute('href', 'https://www.youtube.com/watch?v=mJUuPic6N7k')
    expect(meme).toHaveAttribute('target', '_blank')
    expect(screen.getByRole('link', { name: /장면 모음/ })).toHaveAttribute(
      'href',
      'https://www.youtube.com/watch?v=41KA1anIpZA',
    )
  })

  it('AC-F1-30 썸네일을 누르면 그 영상만 화면 안에서 재생되고, 누르기 전에는 플레이어가 없다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, full)))
    const { container } = renderAt('/docs/strike-ball')
    const play = await screen.findByRole('button', { name: '재생: 네모 안에 오는 것만' })
    expect(container.querySelector('iframe')).toBeNull()
    await userEvent.click(play)
    const player = screen.getByTitle('네모 안에 오는 것만')
    expect(player).toHaveAttribute('src', expect.stringContaining('https://www.youtube-nocookie.com/embed/mJUuPic6N7k'))
    expect(container.querySelectorAll('iframe')).toHaveLength(1)
    // 사이트 안 재생이 막혀도 볼 길이 남는다
    expect(screen.getByRole('link', { name: /네모 안에 오는 것만/ })).toBeInTheDocument()
  })

  it('AC-F1-30 썸네일을 못 불러오면 재생 버튼 없이 유튜브 링크만 남는다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, full)))
    renderAt('/docs/strike-ball')
    const play = await screen.findByRole('button', { name: '재생: 장면 모음' })
    fireEvent.error(play.querySelector('img')!)
    expect(screen.queryByRole('button', { name: '재생: 장면 모음' })).not.toBeInTheDocument()
    expect(screen.getByRole('link', { name: /장면 모음/ })).toBeInTheDocument()
  })

  it('AC-F1-14 밈·영상·그림이 없으면 그 칸을 숨긴다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, bare)))
    renderAt('/docs/hit')
    expect(await screen.findByRole('heading', { name: '안타' })).toBeInTheDocument()
    expect(screen.queryByRole('region', { name: '밈' })).not.toBeInTheDocument()
    expect(screen.queryByRole('region', { name: '실제 장면' })).not.toBeInTheDocument()
    expect(screen.queryByRole('img')).not.toBeInTheDocument()
    expect(screen.queryByText('같이 읽기')).not.toBeInTheDocument()
  })

  it('AC-F1-15 관련 문서는 그 문서로, 기록 읽는 법 칩은 그 부문 카드로 간다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, full)))
    renderAt('/docs/strike-ball')
    expect(await screen.findByRole('link', { name: /볼넷/ })).toHaveAttribute('href', '/docs/walk')
    expect(screen.getByRole('link', { name: /세이브/ })).toHaveAttribute('href', '/guide#sv')
    expect(screen.getByRole('link', { name: '투수' })).toHaveAttribute('href', '/basics?who=PITCHER')
  })

  it('없는 문서면 찾을 수 없다고 알리고 목록으로 돌아갈 수 있다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(404, { code: 'NOT_FOUND' })))
    renderAt('/docs/no-such')
    expect(await screen.findByText('찾을 수 없어요')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: '목록으로 돌아가기' })).toHaveAttribute('href', '/basics')
  })
})
