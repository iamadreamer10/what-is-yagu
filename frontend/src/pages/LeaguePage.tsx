import { useCallback, useState } from 'react'
import { fetchDocs } from '../api/docs'
import { useApi } from '../useApi'
import { DocList, Message, Skeleton } from './BasicsPage'

/** 리그 운영 목록. 야구 기본과 같은 줄 목록이고 "누가" 칩은 없다 (D-123, spec 4장). */
export default function LeaguePage() {
  const [attempt, setAttempt] = useState(0)
  const load = useCallback((signal: AbortSignal) => fetchDocs('LEAGUE', undefined, signal), [])
  const state = useApi(load, attempt)

  return (
    <div>
      <h2 className="mb-3 text-xl font-bold">리그 운영</h2>
      {state.kind === 'loading' && <Skeleton />}
      {state.kind === 'notFound' && <Message title="찾을 수 없어요" />}
      {state.kind === 'error' && <Message title="잠시 뒤에 다시 시도해 주세요" onRetry={() => setAttempt((n) => n + 1)} />}
      {state.kind === 'ok' && <DocList docs={state.data} emptyText="리그 운영 문서는 아직 없어요" />}
    </div>
  )
}
