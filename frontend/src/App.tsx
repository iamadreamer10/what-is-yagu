import { Route, Routes } from 'react-router'
import Layout from './components/Layout'
import BasicsPage from './pages/BasicsPage'
import DocPage from './pages/DocPage'
import HomePage from './pages/HomePage'
import LeaguePage from './pages/LeaguePage'
import { NotFoundPage } from './pages/Placeholder'
import StandingsPage from './pages/StandingsPage'
import StatGuidePage from './pages/StatGuidePage'
import TeamDetailPage from './pages/TeamDetailPage'
import Top5Page from './pages/Top5Page'

function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<HomePage />} />
        <Route path="standings" element={<StandingsPage />} />
        <Route path="teams/:code" element={<TeamDetailPage />} />
        <Route path="top5" element={<Top5Page />} />
        <Route path="basics" element={<BasicsPage />} />
        <Route path="docs/:slug" element={<DocPage />} />
        <Route path="league" element={<LeaguePage />} />
        <Route path="guide" element={<StatGuidePage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}

export default App
