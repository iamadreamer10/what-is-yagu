import { useState } from 'react'
import { Link } from 'react-router'
import { fetchStandings, type Standings } from '../api/standings'
import { useApi } from '../useApi'
import { teamDotClass } from '../teamColors'

// 네 묶음 카드 (명세 4장 홈). 아래 탭과 같은 곳으로 간다.
const SECTIONS = [
  { to: '/basics', title: '야구 기본', line: '공 하나에 무슨 일이?' },
  { to: '/league', title: '리그 운영', line: '10개 팀, 144경기, 가을야구' },
  { to: '/guide', title: '기록 읽는 법', line: '3할이 왜 대단해?' },
  { to: '/standings', title: '팀·선수', line: '어느 팀이 뭐 하는 팀?' },
]

/** 홈. 한 줄 소개, 네 묶음, 시즌 순위 1~3위 미리보기. */
export default function HomePage() {
  return (
    <div>
      <h2 className="text-2xl font-bold">야구, 이거 뭔데?</h2>
      <p className="mt-1 text-sm text-ink-soft">처음 보는 사람을 위한 안내서</p>

      <ul className="mt-5 grid grid-cols-2 gap-3">
        {SECTIONS.map((s) => (
          <li key={s.to}>
            <Link to={s.to} className="flex h-full flex-col rounded-xl border border-line bg-card p-4">
              <span className="text-base font-bold">{s.title}</span>
              <span className="mt-1 flex-1 text-sm text-ink-soft">{s.line}</span>
              <span className="mt-3 border-t border-line pt-2 text-xs font-semibold text-primary">보기 →</span>
            </Link>
          </li>
        ))}
      </ul>

      <StandingsPreview />
    </div>
  )
}

/** 순위 1~3위. 불러오지 못하면 칸을 숨긴다 (홈의 나머지는 그대로 쓸 수 있다). */
function StandingsPreview() {
  const [attempt] = useState(0)
  const state = useApi(fetchStandings, attempt)
  if (state.kind === 'loading') {
    return <div role="status" aria-label="불러오는 중" className="mt-5 h-44 animate-pulse rounded-xl bg-surface-low" />
  }
  if (state.kind !== 'ok') return null
  const data: Standings = state.data
  return (
    <section aria-label="순위 미리보기" className="mt-5 rounded-xl border border-line bg-card p-4">
      <div className="mb-2 flex items-baseline justify-between">
        <h3 className="text-base font-bold">{data.final ? `${data.season} 시즌 최종 순위` : `${data.asOf} 기준 순위`}</h3>
        <span className="text-xs text-ink-soft">1~3위</span>
      </div>
      <ol className="divide-y divide-line">
        {data.teams.slice(0, 3).map((t) => (
          <li key={t.team.code}>
            <Link to={`/teams/${t.team.code}`} className="flex items-center gap-3 py-2.5">
              <span className="w-3 font-mono text-sm text-ink-soft">{t.rank}</span>
              <span aria-hidden="true" className={`inline-block h-5 w-1.5 rounded-sm ${teamDotClass(t.team.code)}`} />
              <span className="flex-1 font-semibold">{t.team.fullName}</span>
              <span className="font-mono text-sm">{t.winPct.toFixed(3)}</span>
            </Link>
          </li>
        ))}
      </ol>
      <Link to="/standings" className="mt-2 block border-t border-line pt-3 text-right text-sm font-semibold text-primary">
        전체 순위 보기 →
      </Link>
    </section>
  )
}
