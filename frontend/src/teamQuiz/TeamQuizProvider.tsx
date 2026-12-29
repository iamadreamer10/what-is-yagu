import { useCallback, useMemo, useState } from 'react'
import { emptyRun, TeamQuizContext, type Run, type TeamQuizStore } from './run'

export function TeamQuizProvider({ children }: { children: React.ReactNode }) {
  const [run, setRun] = useState<Run | null>(null)
  const update = useCallback<TeamQuizStore['update']>(
    (id, patch) => setRun((prev) => ({ ...(prev?.id === id ? prev : emptyRun(id)), ...patch })),
    [],
  )
  const clear = useCallback(() => setRun(null), [])
  const store = useMemo(() => ({ run, update, clear }), [run, update, clear])
  return <TeamQuizContext value={store}>{children}</TeamQuizContext>
}
