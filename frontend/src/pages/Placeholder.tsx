import { Link } from 'react-router'

/** 아직 만들지 않은 화면. */
export function ComingSoon() {
  return (
    <section className="py-10 text-center">
      <p className="text-lg font-bold">준비 중이에요</p>
      <p className="mt-2 text-sm text-ink-soft">이 화면은 곧 열려요.</p>
      <Link to="/top5" className="mt-6 inline-block rounded-full bg-primary px-4 py-2 text-sm font-semibold text-white">
        부문별 TOP 5 보기
      </Link>
    </section>
  )
}

/** 없는 주소 (AC-F1-16). */
export function NotFoundPage() {
  return (
    <section className="py-10 text-center">
      <p className="text-lg font-bold">찾을 수 없어요</p>
      <Link to="/top5" className="mt-6 inline-block rounded-full bg-primary px-4 py-2 text-sm font-semibold text-white">
        목록으로 돌아가기
      </Link>
    </section>
  )
}
