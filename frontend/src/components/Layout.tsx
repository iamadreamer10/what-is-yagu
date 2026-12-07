import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router'

// 아래 탭 4개. 화면이 아직 없는 것은 "준비 중" 화면으로 간다.
const TABS: { to: string; label: string; also?: string[] }[] = [
  { to: '/basics', label: '야구 기본' },
  { to: '/league', label: '리그 운영' },
  { to: '/guide', label: '기록 읽는 법' },
  { to: '/standings', label: '팀·선수', also: ['/top5', '/teams/'] },
]

/** 모든 화면에 같은 틀: 위 서비스 이름과 뒤로 가기, 아래 탭. 넓은 화면은 가운데 한 줄 폭. */
export default function Layout() {
  const navigate = useNavigate()
  const { pathname } = useLocation()
  return (
    <div className="mx-auto flex min-h-screen max-w-md flex-col bg-bg">
      <header className="sticky top-0 z-10 flex items-center gap-2 border-b border-line bg-card px-4 py-3">
        <button
          type="button"
          aria-label="뒤로 가기"
          onClick={() => navigate(-1)}
          className="-ml-1 rounded px-1 text-xl leading-none"
        >
          ←
        </button>
        <h1 className="text-base font-bold">
          <Link to="/">야구!게뭔데</Link>
        </h1>
      </header>
      <main className="flex-1 px-4 pb-24 pt-4">
        <Outlet />
      </main>
      <nav
        aria-label="주 메뉴"
        className="fixed inset-x-0 bottom-0 mx-auto grid max-w-md grid-cols-4 border-t border-line bg-card"
      >
        {TABS.map((t) => (
          <NavLink
            key={t.to}
            to={t.to}
            className={({ isActive }) =>
              `py-3 text-center text-xs font-semibold ${
                isActive || t.also?.some((p) => pathname.startsWith(p)) ? 'text-primary' : 'text-outline'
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
