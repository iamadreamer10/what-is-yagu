/** 밖으로 나가는 링크. 늘 새 탭이고, 글 끝에 ↗ 를 붙여 쓴다 (F1 명세 4번). */
export default function External({ href, children, label }: { href: string; children: React.ReactNode; label?: string }) {
  return (
    <a href={href} target="_blank" rel="noopener noreferrer" aria-label={label} className="font-semibold text-primary">
      {children}
    </a>
  )
}
