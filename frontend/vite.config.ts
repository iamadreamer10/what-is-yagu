/// <reference types="vitest/config" />
import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { createReadStream, existsSync } from 'node:fs'
import { basename, resolve } from 'node:path'
import { defineConfig, type Plugin } from 'vite'

// 문서 그림(content/images/*.svg)을 /images/ 로 내보낸다 (D-115). 배포에서는 Dockerfile이 nginx에 복사한다
function contentImages(): Plugin {
  const dir = resolve(import.meta.dirname, '../content/images')
  return {
    name: 'content-images',
    configureServer(server) {
      server.middlewares.use('/images', (req, res, next) => {
        const name = basename(decodeURIComponent((req.url ?? '').split('?')[0]))
        const file = resolve(dir, name)
        if (!name.endsWith('.svg') || !existsSync(file)) return next()
        res.setHeader('Content-Type', 'image/svg+xml')
        createReadStream(file).pipe(res)
      })
    },
  }
}

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss(), contentImages()],
  // 개발할 때 /api는 로컬 백엔드로 넘긴다 (배포에서는 nginx가 한다)
  server: { proxy: { '/api': 'http://localhost:8080' } },
  test: {
    environment: 'jsdom',
    setupFiles: ['./src/test/setup.ts'],
  },
})
