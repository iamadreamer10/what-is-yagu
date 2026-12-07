import { useCallback, useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import { ApiError, fetchLeaderboard, type Leaderboard, type LeaderRow } from '../api/leaderboard'
import { DEFAULT_STAT, findStat, STATS, type Group } from '../stats'
import SectionTabs from '../components/SectionTabs'
import { teamDotClass } from '../teamColors'

type Result = { kind: 'ok'; data: Leaderboard } | { kind: 'notFound' } | { kind: 'error' }

const GROUP_LABEL: Record<Group, string> = { BATTER: '타자', PITCHER: '투수' }

/** 부문별 TOP 5. 고른 부문은 주소(?stat=hr)에 남는다 (spec 4장). */
export default function Top5Page() {
  const [params, setParams] = useSearchParams()
  const selected = findStat(params.get('stat'))
  const stat = selected ?? findStat(DEFAULT_STAT)!
  const unknownStat = params.has('stat') && !selected

  const [attempt, setAttempt] = useState(0)
  // 어떤 요청의 결과인지 키로 함께 들고 있다가, 지금 요청의 결과가 아니면 "불러오는 중"으로 본다
  const requestKey = `${stat.code}#${attempt}`
  const [done, setDone] = useState<{ key: string; result: Result } | null>(null)
  const state: Result | { kind: 'loading' } = done?.key === requestKey ? done.result : { kind: 'loading' }

  useEffect(() => {
    if (unknownStat) return
    const controller = new AbortController()
    fetchLeaderboard(stat.code, controller.signal)
      .then((data) => setDone({ key: requestKey, result: { kind: 'ok', data } }))
      .catch((e: unknown) => {
        if (controller.signal.aborted) return
        const result: Result = e instanceof ApiError && e.status === 404 ? { kind: 'notFound' } : { kind: 'error' }
        setDone({ key: requestKey, result })
      })
    return () => controller.abort()
  }, [stat.code, unknownStat, requestKey])

  const choose = useCallback(
    (code: string) => setParams({ stat: code }, { replace: false }),
    [setParams],
  )

  if (unknownStat) return <NotFound />

  const chips = STATS.filter((s) => s.group === stat.group)
  return (
    <div>
      <h2 className="mb-3 text-xl font-bold">팀·선수</h2>
      <SectionTabs />

      <div role="tablist" aria-label="타자 또는 투수" className="grid grid-cols-2 gap-1 rounded-lg bg-surface p-1">
        {(['BATTER', 'PITCHER'] as const).map((g) => (
          <button
            key={g}
            role="tab"
            type="button"
            aria-selected={stat.group === g}
            onClick={() => choose(STATS.find((s) => s.group === g)!.code)}
            className={`rounded-md py-2 text-sm font-semibold ${
              stat.group === g ? 'bg-card text-primary shadow-sm' : 'text-ink-soft'
            }`}
          >
            {GROUP_LABEL[g]}
          </button>
        ))}
      </div>

      <div className="mt-3 flex flex-wrap gap-2" aria-label="기록 부문">
        {chips.map((s) => (
          <button
            key={s.code}
            type="button"
            aria-pressed={s.code === stat.code}
            onClick={() => choose(s.code)}
            className={`rounded-full border px-3 py-1 text-xs font-semibold ${
              s.code === stat.code
                ? 'border-primary bg-primary text-white'
                : 'border-line bg-card text-ink-soft'
            }`}
          >
            {s.name}
          </button>
        ))}
      </div>

      {state.kind === 'loading' && <Skeleton />}
      {state.kind === 'notFound' && <NotFound />}
      {state.kind === 'error' && <ErrorBox onRetry={() => setAttempt((n) => n + 1)} />}
      {state.kind === 'ok' && <Board data={state.data} />}
    </div>
  )
}

function seasonLabel(d: Leaderboard): string {
  // 시즌이 끝났으면 "최종", 아니면 기준 날짜 (AC-F1-18)
  return d.final ? `${d.season} 시즌 최종 기록` : `${d.asOf} 기준`
}

function Board({ data }: { data: Leaderboard }) {
  return (
    <section className="mt-4">
      <p className="mb-2 text-xs font-medium text-ink-soft">{seasonLabel(data)}</p>
      <ol className="divide-y divide-line overflow-hidden rounded-xl border border-line bg-card">
        {data.players.map((p, i) => (
          <Row key={`${p.rank}-${p.name}-${i}`} row={p} />
        ))}
      </ol>
    </section>
  )
}

function Row({ row }: { row: LeaderRow }) {
  return (
    <li className="flex items-center gap-3 px-4 py-3">
      <span className="w-4 font-mono text-sm font-semibold text-ink-soft">{row.rank}</span>
      <div className="min-w-0 flex-1">
        <a
          href={row.searchUrl}
          target="_blank"
          rel="noopener noreferrer"
          className="text-base font-bold"
          aria-label={`${row.name} 네이버 검색 (새 탭)`}
        >
          {row.name} ↗
        </a>
        <p className="mt-0.5 flex items-center gap-1.5 text-xs text-ink-soft">
          <span aria-hidden="true" className={`inline-block size-2 rounded-full ${teamDotClass(row.team.code)}`} />
          {row.team.shortName}
        </p>
      </div>
      <div className="text-right">
        <p className="font-mono text-sm font-semibold">{row.valueText}</p>
        {row.guide ? (
          <p className="mt-1 text-xs">
            <span className="mr-1 rounded bg-primary-tint px-1.5 py-0.5 font-semibold text-primary">
              {row.guide.grade}등급
            </span>
            {row.guide.label}
          </p>
        ) : (
          <p className="mt-1 text-xs text-outline">기준표 준비 중</p>
        )}
      </div>
    </li>
  )
}

function Skeleton() {
  return (
    <div className="mt-4" role="status" aria-label="불러오는 중">
      <div className="mb-2 h-3 w-32 rounded bg-surface" />
      <div className="space-y-px overflow-hidden rounded-xl border border-line">
        {[0, 1, 2, 3, 4].map((i) => (
          <div key={i} className="h-16 animate-pulse bg-surface-low" />
        ))}
      </div>
    </div>
  )
}

function NotFound() {
  return (
    <section className="py-10 text-center">
      <p className="text-lg font-bold">찾을 수 없어요</p>
      <Link
        to="/top5"
        className="mt-4 inline-block rounded-full bg-primary px-4 py-2 text-sm font-semibold text-white"
      >
        목록으로 돌아가기
      </Link>
    </section>
  )
}

function ErrorBox({ onRetry }: { onRetry: () => void }) {
  return (
    <section className="py-10 text-center" role="alert">
      <p className="text-lg font-bold">잠시 뒤에 다시 시도해 주세요</p>
      <button
        type="button"
        onClick={onRetry}
        className="mt-4 rounded-full bg-primary px-4 py-2 text-sm font-semibold text-white"
      >
        다시 시도
      </button>
    </section>
  )
}
