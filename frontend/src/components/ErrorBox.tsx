/** 서버 오류 안내와 다시 시도 (F1 명세 9번). */
export default function ErrorBox({ onRetry }: { onRetry: () => void }) {
  return (
    <section className="py-10 text-center" role="alert">
      <p className="text-lg font-bold">잠시 뒤에 다시 시도해 주세요</p>
      <button type="button" onClick={onRetry} className="mt-4 rounded-full bg-primary px-4 py-2 text-sm font-semibold text-white">
        다시 시도
      </button>
    </section>
  )
}
