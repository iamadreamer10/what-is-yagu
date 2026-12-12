import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router'
import { fetchStatGuides, type StatCard, type StatGuides } from '../api/statGuides'
import { bandRange } from '../statGuideFormat'
import { findStat, type Group } from '../stats'
import { useApi } from '../useApi'
import { useDocs } from '../useDocs'

const GROUP_LABEL: Record<Group, string> = { BATTER: '타자', PITCHER: '투수' }

/** 구간 막대 색. 좋은 구간(1등급)일수록 진하다. */
const BAR = ['bg-tier-1', 'bg-tier-2', 'bg-tier-3', 'bg-tier-4', 'bg-surface']

/**
 * 비율 기록은 규정타석·규정이닝을 채운 선수만 순위에 든다 (spec 4장).
 * 자세한 설명은 타율·이닝 카드에 있어 그 카드로 잇는다. 설명이 있는 카드 자신은 링크 없이 안내만.
 */
const QUALIFY: Record<string, { text: string; to?: string }> = {
  avg: { text: '규정타석을 채운 타자만' },
  obp: { text: '규정타석을 채운 타자만', to: 'avg' },
  slg: { text: '규정타석을 채운 타자만', to: 'avg' },
  ops: { text: '규정타석을 채운 타자만', to: 'avg' },
  era: { text: '규정이닝을 채운 투수만', to: 'ip' },
  whip: { text: '규정이닝을 채운 투수만', to: 'ip' },
}

/** 기록 읽는 법. 직관·중계에서 본 숫자가 어느 정도인지 가늠하게 돕는다 (D-102). 주소의 #hr 로 그 카드에 바로 간다. */
export default function StatGuidePage() {
  const [attempt, setAttempt] = useState(0)
  const state = useApi(fetchStatGuides, attempt)

  return (
    <div>
      {state.kind === 'loading' && <Skeleton />}
      {state.kind === 'notFound' && <Message title="찾을 수 없어요" />}
      {state.kind === 'error' && <Message title="잠시 뒤에 다시 시도해 주세요" onRetry={() => setAttempt((n) => n + 1)} />}
      {state.kind === 'ok' && <Guide data={state.data} />}
    </div>
  )
}

function Guide({ data }: { data: StatGuides }) {
  const docs = useDocs()
  const titles = new Map(docs.map((d) => [d.slug, d.title]))
  const hasBasics = docs.some((d) => d.kind === 'BASICS')
  const { hash } = useLocation()
  const target = hash.replace('#', '')
  const [group, setGroup] = useState<Group>(findStat(target)?.group ?? 'BATTER')
  // 같은 화면에서 주소의 #만 바뀌어도(#era 등) 그 카드의 칸으로 바꾼다
  const [seenTarget, setSeenTarget] = useState(target)
  if (seenTarget !== target) {
    setSeenTarget(target)
    const stat = findStat(target)
    if (stat) setGroup(stat.group)
  }

  // TOP 5 등에서 #hr 로 들어오면 그 카드의 칸(타자/투수)이 열린 채로 시작하고, 카드로 내려간다
  useEffect(() => {
    if (!findStat(target)) return
    requestAnimationFrame(() => document.getElementById(target)?.scrollIntoView?.({ block: 'start' }))
  }, [target])

  const cards = group === 'BATTER' ? data.batter : data.pitcher
  return (
    <div>
      <div className="mb-1 flex items-center justify-between gap-2">
        <h2 className="text-xl font-bold">기록 읽는 법</h2>
        <span className="shrink-0 rounded bg-primary-tint px-2 py-0.5 text-xs font-semibold text-primary">
          {data.basisSeason} KBO 기준
        </span>
      </div>
      <p className="mb-3 text-xs text-ink-soft">
        주전으로 한 시즌(144경기)을 다 뛴 선수 기준 ※ 리그 트렌드에 따라 달라질 수 있음
      </p>
      {/* 야구 기본 문서가 없으면 숨긴다 (D-101, AC-F1-29) */}
      {hasBasics && (
        <Link
          to="/basics"
          className="mb-3 flex items-center justify-between rounded-lg bg-primary-tint px-3 py-2 text-sm"
        >
          <span className="text-ink-soft">무슨 소리인지 모르겠어요</span>
          <span className="font-semibold text-primary">야구 기본부터 →</span>
        </Link>
      )}

      <div role="tablist" aria-label="타자 또는 투수" className="grid grid-cols-2 gap-1 rounded-lg bg-surface p-1">
        {(['BATTER', 'PITCHER'] as const).map((g) => (
          <button
            key={g}
            role="tab"
            type="button"
            aria-selected={group === g}
            onClick={() => setGroup(g)}
            className={`rounded-md py-2 text-sm font-semibold ${
              group === g ? 'bg-card text-primary shadow-sm' : 'text-ink-soft'
            }`}
          >
            {GROUP_LABEL[g]}
          </button>
        ))}
      </div>

      <div className="mt-4 space-y-4">
        {cards.map((c) => (
          <Card key={c.stat} card={c} titles={titles} />
        ))}
      </div>
    </div>
  )
}

function Card({ card, titles }: { card: StatCard; titles: Map<string, string> }) {
  const graded = card.bands.length > 0
  const qualify = QUALIFY[card.stat]
  return (
    <section id={card.stat} aria-labelledby={`${card.stat}-title`} className="scroll-mt-20 rounded-xl border border-line bg-card p-4">
      <div className="mb-3 flex items-baseline justify-between gap-2">
        <h3 id={`${card.stat}-title`} className="text-base font-bold">
          {card.statName}
          {card.better && (
            <span className="font-medium text-ink-soft"> · {card.better === 'HIGH' ? '높을수록 좋음' : '낮을수록 좋음'}</span>
          )}
        </h3>
        <Link to={`/top5?stat=${card.stat}`} className="shrink-0 text-xs font-semibold text-primary">
          TOP 5 →
        </Link>
      </div>

      {graded && (
        <ol className="space-y-3">
          {card.bands.map((b, i) => (
            <li key={b.grade} className="flex gap-3">
              <span aria-hidden="true" className={`w-1.5 shrink-0 rounded-full ${BAR[Math.min(i, BAR.length - 1)]}`} />
              <div className="min-w-0 flex-1">
                <div className="flex flex-wrap items-baseline justify-between gap-x-2">
                  <p className="font-mono text-sm font-semibold text-primary">{bandRange(card.stat, b)}</p>
                  <p className="ml-auto text-right text-sm font-semibold">{b.label}</p>
                </div>
                {b.explanation && <p className="mt-0.5 text-sm text-ink-soft">{b.explanation}</p>}
                <TermChips slugs={b.termSlugs} titles={titles} />
              </div>
            </li>
          ))}
        </ol>
      )}

      {card.note && (
        <div className={graded ? 'mt-4 border-t border-line pt-3' : ''}>
          {!graded && <p className="mb-1 text-xs font-semibold text-ink-soft">어떻게 쌓이나</p>}
          <p className="text-sm leading-relaxed">{card.note}</p>
          <TermChips slugs={card.termSlugs} titles={titles} />
        </div>
      )}

      {qualify && (
        <p className="mt-3 flex items-center justify-between border-t border-line pt-3 text-xs text-ink-soft">
          <span>{qualify.text}</span>
          {qualify.to && (
            <Link to={{ hash: qualify.to }} className="font-semibold text-primary underline">
              {qualify.to === 'avg' ? '규정타석이란?' : '규정이닝이란?'}
            </Link>
          )}
        </p>
      )}
    </section>
  )
}

/** 관련 용어 칩. 문서가 있는 것만 보인다 (D-097). */
function TermChips({ slugs, titles }: { slugs: string[]; titles: Map<string, string> }) {
  const shown = slugs.filter((s) => titles.has(s))
  if (shown.length === 0) return null
  return (
    <ul aria-label="관련 용어" className="mt-2 flex flex-wrap gap-1.5">
      {shown.map((s) => (
        <li key={s}>
          <Link
            to={`/docs/${s}`}
            className="inline-block rounded-full border border-line bg-card px-2.5 py-0.5 text-xs font-semibold text-primary"
          >
            {titles.get(s)} ›
          </Link>
        </li>
      ))}
    </ul>
  )
}

function Skeleton() {
  return (
    <div role="status" aria-label="불러오는 중">
      <div className="mb-4 h-6 w-32 rounded bg-surface" />
      <div className="space-y-4">
        {[0, 1].map((i) => (
          <div key={i} className="h-56 animate-pulse rounded-xl bg-surface-low" />
        ))}
      </div>
    </div>
  )
}

function Message({ title, onRetry }: { title: string; onRetry?: () => void }) {
  return (
    <section className="py-10 text-center" role={onRetry ? 'alert' : undefined}>
      <p className="text-lg font-bold">{title}</p>
      {onRetry && (
        <button
          type="button"
          onClick={onRetry}
          className="mt-4 rounded-full bg-primary px-4 py-2 text-sm font-semibold text-white"
        >
          다시 시도
        </button>
      )}
    </section>
  )
}
