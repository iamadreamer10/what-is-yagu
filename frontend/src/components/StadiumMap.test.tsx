import { act, render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it } from 'vitest'
import type { KakaoMaps } from '../kakaoMaps'
import StadiumMap from './StadiumMap'

// L1: 진짜 카카오맵 SDK는 부르지 않는다. jsdom은 <script src>를 받아 오지 않으므로
// 붙은 script 태그에 load/error 이벤트를 직접 일으키고, window.kakao 는 가짜로 둔다.

function sdkScript() {
  return document.querySelector<HTMLScriptElement>('script[src*="dapi.kakao.com"]')
}

function fakeKakao() {
  const made = { map: null as null | { center: unknown; options: unknown }, marker: null as unknown, zoomable: true }
  const maps = {
    load: (cb: () => void) => cb(),
    LatLng: class {
      lat: number
      lng: number
      constructor(lat: number, lng: number) { this.lat = lat; this.lng = lng }
    },
    Map: class {
      constructor(_el: HTMLElement, options: { center: unknown }) { made.map = { center: options.center, options } }
      addControl() {}
      setZoomable(z: boolean) { made.zoomable = z }
    },
    Marker: class { constructor(o: unknown) { made.marker = o } },
    ZoomControl: class {},
    ControlPosition: { RIGHT: 'R' },
  } as unknown as KakaoMaps
  return { maps, made }
}

afterEach(() => {
  sdkScript()?.remove()
  delete window.kakao
})

describe('구장 지도 (F1, L1)', () => {
  it('AC-F1-28 키가 없으면 아무것도 그리지 않고 SDK도 부르지 않는다', () => {
    const { container } = render(<StadiumMap name="사직야구장" latitude={35.194} longitude={129.0615} appKey="" />)
    expect(container).toBeEmptyDOMElement()
    expect(sdkScript()).toBeNull()
  })

  it('AC-F1-28 좌표가 없으면 아무것도 그리지 않는다', () => {
    const { container } = render(<StadiumMap name="사직야구장" latitude={null} longitude={null} appKey="test-key" />)
    expect(container).toBeEmptyDOMElement()
    expect(sdkScript()).toBeNull()
  })

  it('AC-F1-28 SDK를 못 불러오면 지도 칸이 사라진다', async () => {
    const { container } = render(<StadiumMap name="사직야구장" latitude={35.194} longitude={129.0615} appKey="test-key" />)
    expect(screen.getByRole('region', { name: '사직야구장 위치 지도' })).toHaveAttribute('aria-busy', 'true')
    const script = sdkScript()
    expect(script?.src).toContain('appkey=test-key')
    expect(script?.src).toContain('autoload=false')
    await act(async () => {
      script?.dispatchEvent(new Event('error'))
    })
    expect(container).toBeEmptyDOMElement()
    expect(sdkScript()).toBeNull()
  })

  it('AC-F1-28 SDK를 불러오면 구장 좌표에 핀을 꽂고 끌기·손가락 확대는 끈다', async () => {
    const { maps, made } = fakeKakao()
    render(<StadiumMap name="사직야구장" latitude={35.194} longitude={129.0615} appKey="test-key" />)
    window.kakao = { maps }
    await act(async () => {
      sdkScript()?.dispatchEvent(new Event('load'))
    })
    expect(screen.getByRole('region', { name: '사직야구장 위치 지도' })).toHaveAttribute('aria-busy', 'false')
    expect(made.map?.center).toEqual({ lat: 35.194, lng: 129.0615 })
    expect(made.map?.options).toMatchObject({ draggable: false })
    expect(made.zoomable).toBe(false)
    expect(made.marker).toMatchObject({ position: { lat: 35.194, lng: 129.0615 }, title: '사직야구장' })
  })
})
