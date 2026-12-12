import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../App'
import type { StatGuides } from '../api/statGuides'
import { bandRange } from '../statGuideFormat'

// L1: 화면만. 서버 응답은 가짜로 막는다 (진짜 서버와는 백엔드 L3 StatGuideApiTest가 맞춘다).

const guides: StatGuides = {
  basisSeason: 2026,
  batter: [
    {
      stat: 'hr',
      statName: '홈런',
      better: 'HIGH',
      bands: [
        { grade: 1, minValue: 40, maxValue: null, label: '홈런왕 유력', explanation: null, termSlugs: [] },
        { grade: 2, minValue: 20, maxValue: 40, label: '중심타선감', explanation: '3·4·5번 타자 이야기', termSlugs: ['batting-order'] },
        { grade: 3, minValue: 0, maxValue: 20, label: '응원가에 홈런 안 붙음', explanation: null, termSlugs: [] },
      ],
      note: null,
      termSlugs: [],
    },
    {
      stat: 'obp',
      statName: '출루율',
      better: null,
      bands: [],
      note: '타석에서 살아 나간 비율.',
      termSlugs: ['walk'],
    },
  ],
  pitcher: [
    {
      stat: 'era',
      statName: '평균자책점',
      better: 'LOW',
      bands: [
        { grade: 1, minValue: 0, maxValue: 3, label: '최상위 투수', explanation: null, termSlugs: [] },
        { grade: 2, minValue: 3, maxValue: null, label: '기도해야 함', explanation: null, termSlugs: [] },
      ],
      note: '선발/불펜에 따라 다르다.',
      termSlugs: [],
    },
  ],
}

const docList = { docs: [{ slug: 'walk', title: '볼넷', kind: 'BASICS', who: ['BATTER'] }] }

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

describe('기록 읽는 법 화면 (F1, L1)', () => {
  it('AC-F1-12 기준 시즌과 한 시즌을 다 뛴 주전 기준이라는 안내가 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, guides)))
    renderAt('/guide')
    expect(await screen.findByText('2026 KBO 기준')).toBeInTheDocument()
    expect(screen.getByText(/주전으로 한 시즌\(144경기\)을 다 뛴 선수 기준/)).toBeInTheDocument()
    expect(screen.getByText(/리그 트렌드에 따라 달라질 수 있음/)).toBeInTheDocument()
  })

  it('AC-F1-12 등급 부문은 좋은 구간부터 구간과 한 줄이 나오고, 풀이는 있을 때만 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, guides)))
    renderAt('/guide')
    const card = within(await screen.findByRole('region', { name: /홈런/ }))
    expect(card.getByText(/높을수록 좋음/)).toBeInTheDocument()
    const items = card.getAllByRole('listitem')
    expect(items).toHaveLength(3)
    expect(items[0]).toHaveTextContent('40개 이상')
    expect(items[0]).toHaveTextContent('홈런왕 유력')
    expect(items[1]).toHaveTextContent('20 ~ 39개')
    expect(items[1]).toHaveTextContent('3·4·5번 타자 이야기')
    expect(items[2]).toHaveTextContent('20개 미만')
    expect(card.getByRole('link', { name: 'TOP 5 →' })).toHaveAttribute('href', '/top5?stat=hr')
  })

  it('AC-F1-12 설명 부문은 구간 없이 어떻게 쌓이나와 규정타석 안내가 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, guides)))
    renderAt('/guide')
    const card = within(await screen.findByRole('region', { name: /출루율/ }))
    expect(card.queryByRole('listitem')).not.toBeInTheDocument()
    expect(card.getByText('어떻게 쌓이나')).toBeInTheDocument()
    expect(card.getByText('타석에서 살아 나간 비율.')).toBeInTheDocument()
    expect(card.getByText('규정타석을 채운 타자만')).toBeInTheDocument()
    expect(card.getByRole('link', { name: '규정타석이란?' })).toHaveAttribute('href', '/guide#avg')
  })

  it('AC-F1-29 야구 기본 문서가 아직 없으면 "야구 기본부터" 안내 줄이 없다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, guides)))
    renderAt('/guide')
    await screen.findByText('2026 KBO 기준')
    expect(screen.queryByText(/야구 기본부터/)).not.toBeInTheDocument()
  })

  it('AC-F1-29 야구 기본 문서가 있으면 "야구 기본부터" 줄이 있고 누르면 야구 기본 목록으로 간다', async () => {
    vi.stubGlobal('fetch', vi.fn((url: string) => (url.startsWith('/api/docs') ? respond(200, docList) : respond(200, guides))))
    renderAt('/guide')
    expect(await screen.findByRole('link', { name: /야구 기본부터/ })).toHaveAttribute('href', '/basics')
  })

  it('관련 용어 칩은 문서가 있는 것만 보이고 그 문서로 간다 (D-097)', async () => {
    vi.stubGlobal('fetch', vi.fn((url: string) => (url.startsWith('/api/docs') ? respond(200, docList) : respond(200, guides))))
    renderAt('/guide')
    const obp = within(await screen.findByRole('region', { name: /출루율/ }))
    expect(await obp.findByRole('link', { name: /볼넷/ })).toHaveAttribute('href', '/docs/walk')
    // batting-order 는 문서가 없어서 칩이 없다
    const hr = within(screen.getByRole('region', { name: /홈런/ }))
    expect(hr.queryByRole('list', { name: '관련 용어' })).not.toBeInTheDocument()
  })

  it('투수 칸으로 바꾸면 투수 카드가 나오고, 낮을수록 좋은 부문은 그렇게 적힌다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, guides)))
    renderAt('/guide')
    await screen.findByRole('region', { name: /홈런/ })
    await userEvent.click(screen.getByRole('tab', { name: '투수' }))
    const card = within(screen.getByRole('region', { name: /평균자책점/ }))
    expect(card.getByText(/낮을수록 좋음/)).toBeInTheDocument()
    expect(card.getAllByRole('listitem')[0]).toHaveTextContent('3.00 미만')
    expect(card.getAllByRole('listitem')[1]).toHaveTextContent('3.00 이상')
    expect(screen.queryByRole('region', { name: /홈런/ })).not.toBeInTheDocument()
  })

  it('주소에 #era 가 있으면 투수 칸이 열린 채로 시작한다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, guides)))
    renderAt('/guide#era')
    expect(await screen.findByRole('region', { name: /평균자책점/ })).toBeInTheDocument()
    expect(screen.getByRole('tab', { name: '투수' })).toHaveAttribute('aria-selected', 'true')
  })

  it('규정이닝이란? 링크는 같은 화면의 이닝 카드(#ip)로 간다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(200, guides)))
    renderAt('/guide#era')
    const card = within(await screen.findByRole('region', { name: /평균자책점/ }))
    expect(card.getByRole('link', { name: '규정이닝이란?' })).toHaveAttribute('href', '/guide#ip')
  })

  it('서버 오류면 다시 시도 버튼이 나온다', async () => {
    vi.stubGlobal('fetch', vi.fn(() => respond(500, { traceId: 't' })))
    renderAt('/guide')
    expect(await screen.findByRole('alert')).toHaveTextContent('잠시 뒤에 다시 시도해 주세요')
  })
})

describe('구간 표기 (F1, L1)', () => {
  it('타율은 소수 셋째 자리, 끝은 한 칸 아래로 적는다', () => {
    expect(bandRange('avg', { minValue: 0.33, maxValue: null })).toBe('0.330 이상')
    expect(bandRange('avg', { minValue: 0.3, maxValue: 0.33 })).toBe('0.300 ~ 0.329')
    expect(bandRange('avg', { minValue: 0, maxValue: 0.25 })).toBe('0.250 미만')
  })

  it('평균자책점은 소수 둘째 자리다', () => {
    expect(bandRange('era', { minValue: 4, maxValue: 5 })).toBe('4.00 ~ 4.99')
  })
})
