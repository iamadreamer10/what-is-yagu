import { useEffect, useState } from 'react'
import { fetchDocs, type DocSummary } from './api/docs'

/**
 * 있는 문서 목록 (본문 없이). 다른 화면에서 "문서가 있을 때만" 링크를 띄울 때 쓴다 (D-096, D-097, D-101).
 * 못 불러오면 빈 목록으로 보고 링크를 숨긴다. 링크가 안 보일 뿐 그 화면은 그대로 쓸 수 있다.
 */
export function useDocs(): DocSummary[] {
  const [docs, setDocs] = useState<DocSummary[]>([])
  useEffect(() => {
    const controller = new AbortController()
    fetchDocs(undefined, undefined, controller.signal)
      .then((list) => {
        if (Array.isArray(list)) setDocs(list)
      })
      .catch(() => {
        // 숨긴 채로 둔다
      })
    return () => controller.abort()
  }, [])
  return docs
}
