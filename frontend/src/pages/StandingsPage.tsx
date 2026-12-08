import { useState } from 'react'
import { Link } from 'react-router'
import { fetchStandings, type Standings, type StandingRow } from '../api/standings'
import { useApi } from '../useApi'
import SectionTabs from '../components/SectionTabs'
import { teamDotClass } from '../teamColors'

const KBO_URL = 'https://www.koreabaseball.com/Record/TeamRank/TeamRankDaily.aspx'

/** 팀 순위표. 한국시리즈 우승팀은 황금 띠로 따로 표시한다 (AC-F1-01, 02, 18). */
export default function StandingsPage() {
  const [attempt, setAttempt] = useState(0)
  const state = useApi(fetchStandings, attempt)

  return (
    <div>
      <h2 className="mb-3 text-xl font-bold">팀·선수</h2>
      <SectionTabs />
      {state.kind === 'loading' && <Skeleton />}
      {state.kind === 'notFound' && <Message title="찾을 수 없어요" />}
      {state.kind === 'error' && <Message title="잠시 뒤에 다시 시도해 주세요" onRetry={() => setAttempt((n) => n + 1)} />}
      {state.kind === 'ok' && <Table data={state.data} />}
    </div>
  )
}

function seasonLabel(d: Standings): string {
  return d.final ? `${d.season} 시즌 최종 기록` : `${d.asOf} 기준`
}

function fmt(n: number | null, digits: number): string {
  return n == null ? '-' : n.toFixed(digits)
}

function Table({ data }: { data: Standings }) {
  const [more, setMore] = useState(false)
  return (
    <section>
      <div className="mb-2 flex items-center justify-between text-xs font-medium text-ink-soft">
        <p>{seasonLabel(data)}</p>
        <a href={KBO_URL} target="_blank" rel="noopener noreferrer" className="text-primary">
          실시간은 KBO ↗
        </a>
      </div>
      <p className="mb-2 text-sm text-ink-soft">팀을 누르면 팀 소개를 볼 수 있어요</p>
      <div className="grid grid-cols-[1.5rem_1fr_auto_3rem_2.5rem_0.5rem] gap-x-1.5 px-4 pb-1 text-xs text-outline" aria-hidden="true">
        <span>순위</span>
        <span>팀</span>
        <span className="text-right">승-패-무</span>
        <span className="text-right">승률</span>
        <span className="text-right">게임차</span>
        <span />
      </div>
      <ol className="divide-y divide-line overflow-hidden rounded-xl border border-line bg-card">
        {data.teams.map((t) => (
          <Row key={t.team.code} row={t} more={more} />
        ))}
      </ol>
      <button
        type="button"
        aria-expanded={more}
        onClick={() => setMore((v) => !v)}
        className="mt-3 w-full rounded-lg border border-line bg-card py-2 text-sm font-semibold text-ink-soft"
      >
        {more ? '접기 −' : '더 보기 +'}
      </button>
      <p className="mt-4 text-sm text-ink-soft">
        1위가 꼭 우승팀은 아니에요 →{' '}
        <Link to="/league" className="font-semibold text-primary">
          가을야구 알아보기
        </Link>
      </p>
    </section>
  )
}

function Row({ row, more }: { row: StandingRow; more: boolean }) {
  return (
    <li className={row.koreanSeriesWinner ? 'border-l-4 border-gold-strip bg-gold-tint' : 'border-l-4 border-transparent'}>
      <Link
        to={`/teams/${row.team.code}`}
        aria-label={`${row.team.shortName} 팀 상세`}
        className="grid grid-cols-[1.5rem_1fr_auto_3rem_2.5rem_0.5rem] items-center gap-x-1.5 px-3 py-3"
      >
        <span className="font-mono text-sm font-semibold text-ink-soft">{row.rank}</span>
        <span className="flex min-w-0 items-center gap-2 text-base font-bold">
          <span aria-hidden="true" className={`inline-block h-5 w-1.5 shrink-0 rounded-sm ${teamDotClass(row.team.code)}`} />
          <span className="truncate">{row.team.shortName}</span>
          {row.koreanSeriesWinner && (
            <span className="shrink-0 rounded bg-gold-strip px-1.5 py-0.5 text-xs font-bold text-white">우승</span>
          )}
        </span>
        <span className="text-right font-mono text-sm">
          {row.wins}-{row.losses}-{row.draws}
        </span>
        <span className="text-right font-mono text-sm">{fmt(row.winPct, 3)}</span>
        <span className="text-right font-mono text-sm">{fmt(row.gamesBehind, 1)}</span>
        <span aria-hidden="true" className="text-right text-outline">›</span>
      </Link>
      {more && (
        <dl className="flex gap-4 px-3 pb-3 pl-[2.75rem] text-xs text-ink-soft">
          <div className="flex gap-1">
            <dt>연속</dt>
            <dd className="font-mono font-semibold text-ink">{row.streak ?? '-'}</dd>
          </div>
          <div className="flex gap-1">
            <dt>팀 타율</dt>
            <dd className="font-mono font-semibold text-ink">{fmt(row.teamAvg, 3)}</dd>
          </div>
          <div className="flex gap-1">
            <dt>팀 평균자책점</dt>
            <dd className="font-mono font-semibold text-ink">{fmt(row.teamEra, 2)}</dd>
          </div>
        </dl>
      )}
    </li>
  )
}

function Skeleton() {
  return (
    <div role="status" aria-label="불러오는 중" className="space-y-px overflow-hidden rounded-xl border border-line">
      {Array.from({ length: 10 }, (_, i) => (
        <div key={i} className="h-12 animate-pulse bg-surface-low" />
      ))}
    </div>
  )
}

function Message({ title, onRetry }: { title: string; onRetry?: () => void }) {
  return (
    <section className="py-10 text-center" role={onRetry ? 'alert' : undefined}>
      <p className="text-lg font-bold">{title}</p>
      {onRetry && (
        <button type="button" onClick={onRetry} className="mt-4 rounded-full bg-primary px-4 py-2 text-sm font-semibold text-white">
          다시 시도
        </button>
      )}
    </section>
  )
}
