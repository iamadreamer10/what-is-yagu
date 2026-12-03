import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import App from './App'

describe('App (AC-COM-02, L1)', () => {
  it('AC-COM-02 서비스 이름을 보여 준다', () => {
    render(<App />)
    expect(screen.getByRole('heading', { name: '야구!게뭔데' })).toBeInTheDocument()
  })
})
