import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach, vi } from 'vitest'

// jsdom에는 scrollTo가 없다. 화면을 옮길 때 맨 위로 올리는 코드(Layout)가 부른다.
window.scrollTo = vi.fn() as unknown as typeof window.scrollTo

// L1에서는 카카오맵 SDK를 부르지 않는다. .env.local 에 키가 있어도 비운다 (StadiumMap 테스트는 키를 직접 넘긴다).
vi.stubEnv('VITE_KAKAO_MAP_KEY', '')

// vitest의 globals를 쓰지 않아 Testing Library가 자동으로 정리하지 못한다. 테스트마다 화면을 비운다.
afterEach(() => cleanup())
