import { useEffect, useState } from 'react'
import { ApiError } from './api/leaderboard'

/** error의 status는 서버가 준 상태 코드다. 응답을 받지 못했으면 없다. */
export type ApiState<T> =
  | { kind: 'loading' }
  | { kind: 'ok'; data: T }
  | { kind: 'notFound' }
  | { kind: 'error'; status?: number }

/** 한 번 불러오는 화면용. attempt가 바뀌면 다시 부른다. 지금 요청의 결과가 아니면 "불러오는 중"으로 본다. */
export function useApi<T>(load: (signal: AbortSignal) => Promise<T>, attempt: number): ApiState<T> {
  const [done, setDone] = useState<{ attempt: number; state: ApiState<T> } | null>(null)
  useEffect(() => {
    const controller = new AbortController()
    load(controller.signal)
      .then((data) => setDone({ attempt, state: { kind: 'ok', data } }))
      .catch((e: unknown) => {
        if (controller.signal.aborted) return
        const status = e instanceof ApiError ? e.status : undefined
        setDone({ attempt, state: status === 404 ? { kind: 'notFound' } : { kind: 'error', status } })
      })
    return () => controller.abort()
  }, [load, attempt])
  return done?.attempt === attempt ? done.state : { kind: 'loading' }
}
