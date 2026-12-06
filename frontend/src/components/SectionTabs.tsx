import { NavLink } from 'react-router'

/** "팀·선수" 안에서 팀 순위와 선수 TOP 5를 오가는 두 칸. */
export default function SectionTabs() {
  return (
    <nav aria-label="팀·선수" className="mb-4 grid grid-cols-2 gap-1 rounded-lg bg-surface p-1">
      {[
        { to: '/standings', label: '팀 순위' },
        { to: '/top5', label: '선수 TOP 5' },
      ].map((t) => (
        <NavLink
          key={t.to}
          to={t.to}
          className={({ isActive }) =>
            `rounded-md py-2 text-center text-sm font-semibold ${
              isActive ? 'bg-card text-primary shadow-sm' : 'text-ink-soft'
            }`
          }
        >
          {t.label}
        </NavLink>
      ))}
    </nav>
  )
}
