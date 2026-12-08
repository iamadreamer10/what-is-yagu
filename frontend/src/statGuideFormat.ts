import type { StatBand } from './api/statGuides'

/** 구간 숫자 표기. 소수 자리와 단위 (stat_guides.csv 의 값 단위와 같다). */
const FORMAT: Record<string, { digits: number; unit: string }> = {
  avg: { digits: 3, unit: '' },
  hr: { digits: 0, unit: '개' },
  sb: { digits: 0, unit: '개' },
  era: { digits: 2, unit: '' },
}

/**
 * 구간 표기. 시작 포함·끝 미포함이라 끝은 한 칸 아래로 적는다.
 * 끝이 없으면 "40개 이상", 0부터면 "10개 미만", 나머지는 "20 ~ 29개" (wireframe stats-guide).
 */
export function bandRange(stat: string, band: Pick<StatBand, 'minValue' | 'maxValue'>): string {
  const { digits, unit } = FORMAT[stat] ?? { digits: 0, unit: '' }
  const fmt = (n: number) => n.toFixed(digits)
  if (band.maxValue == null) return `${fmt(band.minValue)}${unit} 이상`
  if (band.minValue === 0) return `${fmt(band.maxValue)}${unit} 미만`
  const step = 1 / 10 ** digits
  return `${fmt(band.minValue)} ~ ${fmt(band.maxValue - step)}${unit}`
}
