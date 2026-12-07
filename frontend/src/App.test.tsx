import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from './App'

describe('App (AC-COM-02, L1)', () => {
  afterEach(() => vi.unstubAllGlobals())

  it('AC-COM-02 서비스 이름을 보여 준다', () => {
    // 첫 화면(홈)이 순위 미리보기 API를 부르므로, 응답이 오지 않는 가짜로 막아 둔다
    vi.stubGlobal('fetch', vi.fn(() => new Promise(() => {})))
    render(
      <MemoryRouter>
        <App />
      </MemoryRouter>,
    )
    expect(screen.getByRole('heading', { name: '야구!게뭔데' })).toBeInTheDocument()
  })
})
