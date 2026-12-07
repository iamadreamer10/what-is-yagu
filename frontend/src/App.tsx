import { Navigate, Route, Routes } from 'react-router'
import Layout from './components/Layout'
import { ComingSoon, NotFoundPage } from './pages/Placeholder'
import StandingsPage from './pages/StandingsPage'
import TeamDetailPage from './pages/TeamDetailPage'
import Top5Page from './pages/Top5Page'

function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        {/* 홈 화면을 만들기 전까지는 완성된 화면으로 보낸다 */}
        <Route index element={<Navigate to="/standings" replace />} />
        <Route path="standings" element={<StandingsPage />} />
        <Route path="teams/:code" element={<TeamDetailPage />} />
        <Route path="top5" element={<Top5Page />} />
        <Route path="basics" element={<ComingSoon />} />
        <Route path="league" element={<ComingSoon />} />
        <Route path="guide" element={<ComingSoon />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}

export default App
