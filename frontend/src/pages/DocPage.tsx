import { useCallback, useState } from 'react'
import { Link, useParams } from 'react-router'
import {
  EMOTION_LABEL,
  fetchDoc,
  WHO_LABEL,
  youtubeThumb,
  youtubeUrl,
  type DocDetail,
  type Video,
} from '../api/docs'
import { Markdown } from '../markdown'
import { useApi } from '../useApi'
import { Message } from './BasicsPage'

/** 문서 상세. 순서: 제목 → 정의 → 그림 → 풀이 → 장면 영상 → 밈 → 꼬리표 → 관련 문서 → 기록 읽는 법 (spec 4장, D-113). */
export default function DocPage() {
  const { slug = '' } = useParams()
  const [attempt, setAttempt] = useState(0)
  const load = useCallback((signal: AbortSignal) => fetchDoc(slug, signal), [slug])
  const state = useApi(load, attempt)

  return (
    <div>
      {state.kind === 'loading' && <Skeleton />}
      {state.kind === 'notFound' && <Message title="찾을 수 없어요" back />}
      {state.kind === 'error' && <Message title="잠시 뒤에 다시 시도해 주세요" onRetry={() => setAttempt((n) => n + 1)} />}
      {state.kind === 'ok' && <Doc doc={state.data} />}
    </div>
  )
}

function Doc({ doc }: { doc: DocDetail }) {
  return (
    <article className="space-y-5">
      <header>
        <h2 className="text-2xl font-bold">{doc.title}</h2>
        <Markdown text={doc.definition} className="mt-3 space-y-2 text-base font-bold leading-relaxed" />
      </header>

      {doc.diagram && (
        <figure className="rounded-xl border border-line bg-card p-3">
          <img src={doc.diagram.url} alt={doc.diagram.alt} className="mx-auto w-full max-w-xs" />
        </figure>
      )}

      <Markdown text={doc.explanation} className="space-y-3 text-[15px] leading-relaxed text-ink" />

      {doc.sceneVideo && (
        <section aria-label="실제 장면">
          <p className="mb-2 text-sm font-semibold text-ink-soft">실제 장면</p>
          <VideoCard video={doc.sceneVideo} />
        </section>
      )}

      {doc.meme && (
        <section aria-label="밈" className="rounded-xl border border-line bg-card p-4">
          <p className="mb-1 text-xs font-semibold text-ink-soft">밈</p>
          <Markdown text={doc.meme} className="space-y-2 text-[15px] leading-relaxed" />
          {doc.memeVideo && (
            <div className="mt-3">
              <VideoCard video={doc.memeVideo} />
            </div>
          )}
        </section>
      )}

      {(doc.who.length > 0 || doc.emotions.length > 0) && (
        <section aria-label="꼬리표" className="flex flex-wrap items-center gap-2">
          <span className="text-sm text-ink-soft">꼬리표</span>
          {doc.who.map((w) => (
            <Link
              key={w}
              to={`/basics?who=${w}`}
              className="rounded bg-primary-tint px-2 py-0.5 text-xs font-semibold text-primary"
            >
              {WHO_LABEL[w]}
            </Link>
          ))}
          {doc.emotions.map((e) => (
            <span key={e} className="rounded bg-surface px-2 py-0.5 text-xs font-semibold text-ink-soft">
              {EMOTION_LABEL[e]}
            </span>
          ))}
        </section>
      )}

      {doc.related.length > 0 && (
        <section aria-labelledby="related-title" className="border-t border-line pt-4">
          <h3 id="related-title" className="mb-2 text-base font-bold">
            같이 읽기
          </h3>
          <ul className="flex flex-wrap gap-2">
            {doc.related.map((r) => (
              <li key={r.slug}>
                <Link
                  to={`/docs/${r.slug}`}
                  className="inline-block rounded-full border border-line bg-card px-3 py-1.5 text-sm font-semibold"
                >
                  {r.title} ›
                </Link>
              </li>
            ))}
          </ul>
        </section>
      )}

      {doc.statLinks.length > 0 && (
        <section aria-label="기록 읽는 법" className="flex flex-wrap items-center gap-2">
          <span className="text-sm text-ink-soft">기록 읽는 법</span>
          {doc.statLinks.map((s) => (
            <Link
              key={s.stat}
              to={`/guide#${s.stat}`}
              className="rounded-full border border-primary px-3 py-1 text-sm font-semibold text-primary"
            >
              {s.label} ›
            </Link>
          ))}
        </section>
      )}
    </article>
  )
}

/** 썸네일 + 제목 + ↗, 누르면 유튜브 새 탭. 썸네일을 못 불러오면 제목 링크만 남긴다 (D-107). */
function VideoCard({ video }: { video: Video }) {
  const [broken, setBroken] = useState(false)
  return (
    <a
      href={youtubeUrl(video.videoId)}
      target="_blank"
      rel="noopener noreferrer"
      className="block overflow-hidden rounded-xl border border-line bg-card"
    >
      {!broken && (
        <img
          src={youtubeThumb(video.videoId)}
          alt=""
          loading="lazy"
          onError={() => setBroken(true)}
          className="aspect-video w-full object-cover"
        />
      )}
      <span className="flex items-start justify-between gap-2 px-3 py-2 text-sm font-semibold">
        <span>{video.title}</span>
        <span aria-label="새 탭" className="shrink-0 text-ink-soft">
          ↗
        </span>
      </span>
    </a>
  )
}

function Skeleton() {
  return (
    <div role="status" aria-label="불러오는 중" className="space-y-4">
      <div className="h-8 w-2/3 rounded bg-surface" />
      <div className="h-12 rounded bg-surface-low" />
      <div className="h-40 animate-pulse rounded-xl bg-surface-low" />
    </div>
  )
}
