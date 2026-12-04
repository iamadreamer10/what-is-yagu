// 팀 색 점. Tailwind가 클래스를 찾을 수 있게 이름을 통째로 적는다 (index.css의 team-*).
const DOT: Record<string, string> = {
  kia: 'bg-team-kia',
  samsung: 'bg-team-samsung',
  lg: 'bg-team-lg',
  doosan: 'bg-team-doosan',
  kt: 'bg-team-kt',
  ssg: 'bg-team-ssg',
  lotte: 'bg-team-lotte',
  hanwha: 'bg-team-hanwha',
  nc: 'bg-team-nc',
  kiwoom: 'bg-team-kiwoom',
}

export function teamDotClass(code: string): string {
  return DOT[code] ?? 'bg-outline'
}
