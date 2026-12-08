import { useEffect, useRef, useState } from 'react'
import { loadKakaoMaps } from '../kakaoMaps'

// 홈구장 위치를 카카오맵(JavaScript API)으로 사이트 안에서 보여 준다 (D-095, AC-F1-28).
// 키가 없거나, 좌표가 없거나, SDK를 못 불러오면 아무것도 그리지 않는다. 그래도 "지도에서 보기 ↗" 링크는 남는다.

interface Props {
  name: string
  latitude: number | null
  longitude: number | null
  /** 테스트에서만 넘긴다. 평소에는 빌드 때 넣은 키를 쓴다. */
  appKey?: string
}

export default function StadiumMap({ name, latitude, longitude, appKey = import.meta.env.VITE_KAKAO_MAP_KEY }: Props) {
  const box = useRef<HTMLDivElement>(null)
  const [state, setState] = useState<'loading' | 'ready' | 'failed'>('loading')
  const usable = Boolean(appKey) && latitude != null && longitude != null

  useEffect(() => {
    if (!usable) return
    let alive = true
    loadKakaoMaps(appKey as string).then(
      (maps) => {
        if (!alive || !box.current) return
        const center = new maps.LatLng(latitude as number, longitude as number)
        // 휴대폰에서 지도가 화면 스크롤을 가로채지 않게 끌기·손가락 확대를 끄고 +/- 버튼만 둔다
        const map = new maps.Map(box.current, { center, level: 4, draggable: false })
        map.setZoomable(false)
        map.addControl(new maps.ZoomControl(), maps.ControlPosition.RIGHT)
        new maps.Marker({ map, position: center, title: name })
        setState('ready')
      },
      () => {
        if (alive) setState('failed')
      },
    )
    return () => {
      alive = false
    }
  }, [usable, appKey, latitude, longitude, name])

  if (!usable || state === 'failed') return null
  return (
    <div
      ref={box}
      role="region"
      aria-label={`${name} 위치 지도`}
      aria-busy={state === 'loading'}
      className="mt-3 h-48 w-full overflow-hidden rounded-lg bg-surface-low"
    />
  )
}
