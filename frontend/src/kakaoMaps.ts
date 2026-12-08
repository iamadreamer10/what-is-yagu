// 카카오맵 JavaScript SDK를 불러온다 (D-095). 지도 그리기는 components/StadiumMap.tsx.

const SDK_URL = 'https://dapi.kakao.com/v2/maps/sdk.js'
const LOAD_TIMEOUT_MS = 8000

// 쓰는 부분만 적는다
interface KakaoLatLng {
  readonly __brand: 'LatLng'
}
interface KakaoMap {
  addControl(control: unknown, position: unknown): void
  setZoomable(zoomable: boolean): void
}
export interface KakaoMaps {
  load(callback: () => void): void
  LatLng: new (lat: number, lng: number) => KakaoLatLng
  Map: new (container: HTMLElement, options: { center: KakaoLatLng; level: number; draggable?: boolean }) => KakaoMap
  Marker: new (options: { map: KakaoMap; position: KakaoLatLng; title?: string }) => unknown
  ZoomControl: new () => unknown
  ControlPosition: { RIGHT: unknown }
}

declare global {
  interface Window {
    kakao?: { maps: KakaoMaps }
  }
}

let loading: Promise<KakaoMaps> | null = null

/** SDK를 한 번만 불러온다. 실패하면 다음에 다시 시도할 수 있게 비운다. */
export function loadKakaoMaps(appKey: string): Promise<KakaoMaps> {
  if (loading) return loading
  loading = new Promise<KakaoMaps>((resolve, reject) => {
    const script = document.createElement('script')
    const timer = window.setTimeout(() => fail(new Error('카카오맵 SDK 시간 초과')), LOAD_TIMEOUT_MS)
    function fail(err: Error) {
      window.clearTimeout(timer)
      script.remove()
      loading = null
      reject(err)
    }
    script.src = `${SDK_URL}?appkey=${encodeURIComponent(appKey)}&autoload=false`
    script.async = true
    script.onload = () => {
      const maps = window.kakao?.maps
      if (!maps) {
        fail(new Error('카카오맵 SDK가 비어 있다'))
        return
      }
      maps.load(() => {
        window.clearTimeout(timer)
        resolve(maps)
      })
    }
    script.onerror = () => fail(new Error('카카오맵 SDK를 불러오지 못했다'))
    document.head.appendChild(script)
  })
  return loading
}
