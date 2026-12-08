import { useCallback, useState } from 'react'
import { Link, useParams } from 'react-router'
import { fetchTeam, type FeaturedPlayer, type Stadium, type TeamDetail, type TopPlayer } from '../api/teams'
import { useApi } from '../useApi'
import StadiumMap from '../components/StadiumMap'
import { teamDotClass } from '../teamColors'

const GROUP_LABEL = { BATTER: '타자', PITCHER: '투수' } as const
const ROOF_LABEL = { OUTDOOR: '지붕 없음', DOME: '돔' } as const
const SOON = '준비 중'

/** 팀 상세. 칸 순서는 명세 4장: 우승 → 시즌 성적 → 대표 선수 → 특이사항 → TOP 5 → 응원가 → 홈구장 (D-086, D-087). */
export default function TeamDetailPage() {
  const { code = '' } = useParams()
  const [attempt, setAttempt] = useState(0)
  const load = useCallback((signal: AbortSignal) => fetchTeam(code, signal), [code])
  const state = useApi(load, attempt)

  if (state.kind === 'loading') return <Skeleton />
  if (state.kind === 'notFound') return <NotFound />
  if (state.kind === 'error') return <ErrorBox onRetry={() => setAttempt((n) => n + 1)} />
  const t = state.data
  return (
    <div className="space-y-6">
      <Header team={t} />
      <Championships team={t} />
      <SeasonStanding team={t} />
      <Featured players={t.featuredPlayers.players} />
      {t.notes.length > 0 && <Notes notes={t.notes} />}
      <TopPlayers players={t.topPlayers} season={t.standing?.season} />
      <CheerSong team={t} />
      <StadiumBox stadium={t.stadium} />
    </div>
  )
}

function Section({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <section aria-label={title}>
      <h3 className="mb-2 text-base font-bold">{title}</h3>
      {children}
    </section>
  )
}

function Card({ children }: { children: React.ReactNode }) {
  return <div className="rounded-xl border border-line bg-card p-4">{children}</div>
}

function Soon() {
  return <p className="text-sm text-outline">{SOON}</p>
}

function External({ href, children, label }: { href: string; children: React.ReactNode; label?: string }) {
  return (
    <a href={href} target="_blank" rel="noopener noreferrer" aria-label={label} className="font-semibold text-primary">
      {children}
    </a>
  )
}

function Header({ team }: { team: TeamDetail }) {
  return (
    <header className={`-mx-4 -mt-4 px-4 py-5 text-white ${teamDotClass(team.code)}`}>
      <p className="text-xs font-semibold opacity-90">{team.city}</p>
      <div className="mt-1 flex items-end justify-between gap-2">
        <h2 className="text-2xl font-bold">{team.fullName}</h2>
        <a href={team.officialSiteUrl} target="_blank" rel="noopener noreferrer" className="shrink-0 text-xs font-semibold underline">
          공식 사이트 ↗
        </a>
      </div>
    </header>
  )
}

function Championships({ team }: { team: TeamDetail }) {
  const { count, years } = team.championships
  return (
    <Section title="우승 기록">
      <Card>
        {count === 0 ? (
          <p className="font-bold">아직 우승이 없어요</p>
        ) : (
          <>
            <p className="text-xl font-bold text-primary">한국시리즈 {count}회</p>
            <ul className="mt-3 flex flex-wrap gap-2">
              {years.map((y) => (
                <li key={y.year} className="rounded bg-primary-tint px-2 py-1 font-mono text-xs font-semibold text-primary">
                  {y.year}
                  {y.nameThen !== team.fullName && <span className="ml-1 font-sans font-normal text-ink-soft">{y.nameThen}</span>}
                </li>
              ))}
            </ul>
          </>
        )}
      </Card>
    </Section>
  )
}

function SeasonStanding({ team }: { team: TeamDetail }) {
  const s = team.standing
  if (!s) {
    return (
      <Section title="최근 시즌 성적">
        <Card>
          <Soon />
        </Card>
      </Section>
    )
  }
  const r = s.row
  const items: [string, string][] = [
    ['순위', `${r.rank}위`],
    ['승-패-무', `${r.wins}-${r.losses}-${r.draws}`],
    ['승률', r.winPct.toFixed(3)],
    ['팀 타율', r.teamAvg == null ? '-' : r.teamAvg.toFixed(3)],
    ['팀 평균자책점', r.teamEra == null ? '-' : r.teamEra.toFixed(2)],
  ]
  return (
    <Section title="최근 시즌 성적">
      <Card>
        <p className="mb-3 text-xs font-medium text-ink-soft">
          {s.final ? `${s.season} 시즌 최종 기록` : `${s.asOf} 기준`}
          {r.koreanSeriesWinner && <span className="ml-2 rounded bg-gold-strip px-1.5 py-0.5 font-bold text-white">우승</span>}
        </p>
        <dl className="grid grid-cols-3 gap-y-3 text-center">
          {items.map(([k, v]) => (
            <div key={k}>
              <dt className="text-xs text-ink-soft">{k}</dt>
              <dd className="font-mono text-base font-semibold">{v}</dd>
            </div>
          ))}
        </dl>
      </Card>
    </Section>
  )
}

function Featured({ players }: { players: FeaturedPlayer[] }) {
  return (
    <Section title="대표 선수">
      {players.length === 0 ? (
        <Card>
          <Soon />
        </Card>
      ) : (
        <ul className="space-y-2">
          {players.map((p) => (
            <li key={p.name} className="rounded-xl border border-line bg-card px-4 py-3">
              <div className="flex items-center gap-2">
                <span className="rounded bg-surface px-1.5 py-0.5 text-xs font-semibold text-ink-soft">{GROUP_LABEL[p.positionGroup]}</span>
                <External href={p.searchUrl} label={`${p.name} 네이버 검색 (새 탭)`}>
                  <span className="text-base text-ink">{p.name} ↗</span>
                </External>
                {p.cheerSongSearchUrl && (
                  <span className="ml-auto text-xs">
                    <External href={p.cheerSongSearchUrl} label={`${p.name} 응원가 유튜브 검색 (새 탭)`}>
                      ▶ 응원가 ↗
                    </External>
                  </span>
                )}
              </div>
              <p className="mt-1 text-sm text-ink-soft">{p.fact}</p>
            </li>
          ))}
        </ul>
      )}
    </Section>
  )
}

function Notes({ notes }: { notes: string[] }) {
  return (
    <Section title="팀 특이사항">
      <Card>
        <ul className="list-disc space-y-1 pl-5 text-sm">
          {notes.map((n) => (
            <li key={n}>{n}</li>
          ))}
        </ul>
      </Card>
    </Section>
  )
}

function TopPlayers({ players, season }: { players: TopPlayer[]; season?: number }) {
  return (
    <Section title={season ? `${season} TOP 5에 든 선수` : 'TOP 5에 든 선수'}>
      {players.length === 0 ? (
        <Card>
          <p className="text-sm text-ink-soft">TOP 5에 든 선수가 없어요</p>
        </Card>
      ) : (
        <ul className="divide-y divide-line overflow-hidden rounded-xl border border-line bg-card">
          {players.map((p) => (
            <li key={p.name} className="px-4 py-3">
              <External href={p.searchUrl} label={`${p.name} 네이버 검색 (새 탭)`}>
                <span className="text-base text-ink">{p.name} ↗</span>
              </External>
              <ul className="mt-1 flex flex-wrap gap-x-3 gap-y-1 text-xs text-ink-soft">
                {p.records.map((r) => (
                  <li key={r.stat}>
                    <Link to={`/top5?stat=${r.stat}`} className="underline-offset-2 hover:underline">
                      {r.statName} {r.rank}위 <span className="font-mono font-semibold text-ink">{r.valueText}</span>
                    </Link>
                  </li>
                ))}
              </ul>
            </li>
          ))}
        </ul>
      )}
    </Section>
  )
}

function CheerSong({ team }: { team: TeamDetail }) {
  return (
    <Section title="응원가">
      <Card>
        {team.cheerSong.title && <p className="font-bold">「{team.cheerSong.title}」</p>}
        <p className={team.cheerSong.title ? 'mt-2 text-sm' : 'text-sm'}>
          <External href={team.cheerSong.youtubeSearchUrl}>
            ▶ {team.cheerSong.title ? '유튜브에서 듣기' : '팀 응원가 유튜브에서 찾기'} ↗
          </External>
        </p>
      </Card>
    </Section>
  )
}

function StadiumBox({ stadium }: { stadium: Stadium }) {
  const facts: [string, string][] = [
    ['개장', stadium.openedYear == null ? SOON : `${stadium.openedYear}년`],
    ['좌석', stadium.capacity == null ? SOON : `${stadium.capacity.toLocaleString('ko-KR')}석`],
    ['지붕', stadium.roof == null ? SOON : ROOF_LABEL[stadium.roof]],
  ]
  return (
    <Section title="홈구장">
      <Card>
        <p className="font-bold">{stadium.name}</p>
        {stadium.note && <p className="mt-1 text-xs text-ink-soft">{stadium.note}</p>}
        {stadium.sharedWith.length > 0 && (
          <p className="mt-1 text-xs text-ink-soft">
            같이 쓰는 팀:{' '}
            {stadium.sharedWith.map((s, i) => (
              <span key={s.code}>
                {i > 0 && ', '}
                <Link to={`/teams/${s.code}`} className="font-semibold text-primary">
                  {s.shortName}
                </Link>
              </span>
            ))}
          </p>
        )}
        <dl className="mt-3 grid grid-cols-3 gap-2 text-center">
          {facts.map(([k, v]) => (
            <div key={k}>
              <dt className="text-xs text-ink-soft">{k}</dt>
              <dd className={`text-sm font-semibold ${v === SOON ? 'text-outline' : ''}`}>{v}</dd>
            </div>
          ))}
        </dl>
        <StadiumMap name={stadium.name} latitude={stadium.latitude} longitude={stadium.longitude} />
        <div className="mt-4 grid grid-cols-2 gap-2 text-center text-sm">
          <a href={stadium.mapUrl} target="_blank" rel="noopener noreferrer" className="rounded-lg border border-line py-2 font-semibold text-primary">
            지도에서 보기 ↗
          </a>
          <a href={stadium.foodSearchUrl} target="_blank" rel="noopener noreferrer" className="rounded-lg border border-line py-2 font-semibold text-primary">
            먹거리 찾아보기 ↗
          </a>
        </div>
      </Card>
    </Section>
  )
}

function Skeleton() {
  return (
    <div role="status" aria-label="불러오는 중" className="space-y-4">
      <div className="-mx-4 -mt-4 h-24 animate-pulse bg-surface" />
      {[0, 1, 2, 3].map((i) => (
        <div key={i} className="h-24 animate-pulse rounded-xl bg-surface-low" />
      ))}
    </div>
  )
}

function NotFound() {
  return (
    <section className="py-10 text-center">
      <p className="text-lg font-bold">찾을 수 없어요</p>
      <Link to="/standings" className="mt-4 inline-block rounded-full bg-primary px-4 py-2 text-sm font-semibold text-white">
        팀 순위로 돌아가기
      </Link>
    </section>
  )
}

function ErrorBox({ onRetry }: { onRetry: () => void }) {
  return (
    <section className="py-10 text-center" role="alert">
      <p className="text-lg font-bold">잠시 뒤에 다시 시도해 주세요</p>
      <button type="button" onClick={onRetry} className="mt-4 rounded-full bg-primary px-4 py-2 text-sm font-semibold text-white">
        다시 시도
      </button>
    </section>
  )
}
