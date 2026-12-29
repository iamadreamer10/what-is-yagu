/** 테두리 있는 흰 칸. */
export default function Card({ children }: { children: React.ReactNode }) {
  return <div className="rounded-xl border border-line bg-card p-4">{children}</div>
}
