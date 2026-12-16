import { useCallback, useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import { fetchDocs, WHO_LABEL, type DocSummary, type Who } from '../api/docs'
import { useApi } from '../useApi'

const WHOS = Object.keys(WHO_LABEL) as Who[]

function isWho(value: string | null): value is Who {
  return value !== null && (WHOS as string[]).includes(value)
}

/** 야구 기본 목록. "누가" 칩 하나로 거르고, 고른 칩은 주소에 남는다(?who=PITCHER) (AC-F1-13, spec 4장). */
export default function BasicsPage() {
  const [params, setParams] = useSearchParams()
  const raw = params.get('who')
  const who = isWho(raw) ? raw : undefined
  const [attempt, setAttempt] = useState(0)
  const load = useCallback((signal: AbortSignal) => fetchDocs('BASICS', who, signal), [who])
  const state = useApi(load, attempt)

  return (
    <div>
      <h2 className="mb-3 text-xl font-bold">야구 기본</h2>
      <div role="group" aria-label="누가" className="-mx-4 mb-4 flex gap-2 overflow-x-auto px-4 pb-1">
        {[undefined, ...WHOS].map((w) => {
          const selected = w === who
          return (
            <button
              key={w ?? 'ALL'}
              type="button"
              aria-pressed={selected}
              onClick={() => setParams(w ? { who: w } : {})}
              className={`shrink-0 rounded-full border px-3 py-1.5 text-sm font-semibold ${
                selected ? 'border-primary bg-primary text-white' : 'border-line bg-card text-ink-soft'
              }`}
            >
              {w ? WHO_LABEL[w] : '전체'}
            </button>
          )
        })}
      </div>

      {state.kind === 'loading' && <Skeleton />}
      {state.kind === 'notFound' && <Message title="찾을 수 없어요" />}
      {state.kind === 'error' && <Message title="잠시 뒤에 다시 시도해 주세요" onRetry={() => setAttempt((n) => n + 1)} />}
      {state.kind === 'ok' && <DocList docs={state.data} emptyText="이 꼬리표의 문서는 아직 없어요" />}
    </div>
  )
}

/** 문서 줄 목록. 야구 기본과 리그 운영 목록이 같이 쓴다 (D-123). 순서는 서버가 준 대로(display_order). */
export function DocList({ docs, emptyText }: { docs: DocSummary[]; emptyText: string }) {
  if (docs.length === 0) {
    return <p className="py-10 text-center text-sm text-ink-soft">{emptyText}</p>
  }
  // 한 줄 = 제목과 화살표. 소제목·오른쪽 작은 글자는 두지 않는다 (D-083)
  return (
    <ul className="divide-y divide-line overflow-hidden rounded-xl border border-line bg-card">
      {docs.map((d) => (
        <li key={d.slug}>
          <Link to={`/docs/${d.slug}`} className="flex items-center justify-between gap-3 px-4 py-3.5">
            <span className="text-[15px] font-medium">{d.title}</span>
            <span aria-hidden="true" className="text-outline">
              ›
            </span>
          </Link>
        </li>
      ))}
    </ul>
  )
}

export function Skeleton() {
  return (
    <div role="status" aria-label="불러오는 중" className="space-y-px overflow-hidden rounded-xl border border-line">
      {[0, 1, 2, 3, 4].map((i) => (
        <div key={i} className="h-12 animate-pulse bg-surface-low" />
      ))}
    </div>
  )
}

export function Message({ title, onRetry, back }: { title: string; onRetry?: () => void; back?: boolean }) {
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
      {back && (
        <Link to="/basics" className="mt-6 inline-block rounded-full bg-primary px-4 py-2 text-sm font-semibold text-white">
          목록으로 돌아가기
        </Link>
      )}
    </section>
  )
}
