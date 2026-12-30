import { useEffect } from 'react'
import { Link, NavLink, Outlet, useLocation, useMatch } from 'react-router'
import { isTeamQuizVisible, TEAM_QUIZ_PATH } from '../teamQuiz/visible'

// 아래 탭 5개 (D-090). 화면이 아직 없는 것은 "준비 중" 화면으로 간다.
const TABS: { to: string; label: string; also?: string[] }[] = [
  { to: '/', label: '홈' },
  { to: '/basics', label: '야구 기본', also: ['/docs/'] },
  { to: '/league', label: '리그 운영' },
  { to: '/guide', label: '기록 읽는 법' },
  { to: '/standings', label: '팀·선수', also: ['/top5', '/teams/'] },
]

/** 상위 화면 (D-089). 아래 탭으로 바로 가는 화면은 상위 화면이 없다. */
function parentOf(pathname: string): { to: string; label: string } | null {
  if (pathname.startsWith('/teams/')) return { to: '/standings', label: '팀 순위로' }
  if (pathname.startsWith('/docs/')) return { to: '/basics', label: '야구 기본 목록으로' }
  return null
}

/** 우측 상단 버튼 (D-132). 누르는 칸은 위쪽 줄 높이만큼 넓히고, 줄 높이는 바꾸지 않는다. */
function TeamQuizButton({ filled }: { filled: boolean }) {
  return (
    <Link to={TEAM_QUIZ_PATH} className="-my-3 ml-auto flex min-h-12 shrink-0 items-center">
      <span
        className={`whitespace-nowrap rounded-full border border-primary px-3 py-1 text-xs font-semibold ${
          filled ? 'bg-primary text-white' : 'text-primary'
        }`}
      >
        내 응원팀은?
      </span>
    </Link>
  )
}

/** 모든 화면에 같은 틀: 위 서비스 이름과 ←(상위 화면), 응원팀 버튼, 아래 탭. 넓은 화면은 가운데 한 줄 폭. */
export default function Layout() {
  const { pathname } = useLocation()
  const quizVisible = isTeamQuizVisible()
  // 닫혀 있으면 이 주소는 없는 화면이므로 F1의 다른 없는 주소와 똑같이 다룬다
  const onQuiz = useMatch(TEAM_QUIZ_PATH) !== null && quizVisible
  const parent = onQuiz ? { to: '/', label: '홈으로' } : parentOf(pathname)
  // 다른 화면으로 옮기면 맨 위에서 시작한다 (D-090)
  useEffect(() => {
    window.scrollTo(0, 0)
  }, [pathname])
  return (
    <div className="mx-auto flex min-h-screen max-w-md flex-col bg-bg">
      <header className="sticky top-0 z-10 flex items-center gap-2 border-b border-line bg-card px-4 py-3">
        {parent && (
          <Link to={parent.to} aria-label={parent.label} className="-ml-1 rounded px-1 text-xl leading-none">
            ←
          </Link>
        )}
        <h1 className="text-base font-bold">
          <Link to="/">야구!게뭔데</Link>
        </h1>
        {quizVisible && !onQuiz && <TeamQuizButton filled={pathname === '/'} />}
      </header>
      <main className="flex-1 px-4 pb-24 pt-4">
        <Outlet />
      </main>
      <nav
        aria-label="주 메뉴"
        className="fixed inset-x-0 bottom-0 mx-auto grid max-w-md grid-cols-5 border-t border-line bg-card"
      >
        {TABS.map((t) => (
          <NavLink
            key={t.to}
            to={t.to}
            end={t.to === '/'}
            className={({ isActive }) =>
              `whitespace-nowrap py-3 text-center text-xs font-semibold ${
                isActive || (onQuiz && t.to === '/') || t.also?.some((p) => pathname.startsWith(p)) ? 'text-primary' : 'text-outline'
              }`
            }
          >
            {t.label}
          </NavLink>
        ))}
      </nav>
    </div>
  )
}
