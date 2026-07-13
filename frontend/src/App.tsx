import { Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import Harbor from './pages/Harbor'
import Telos from './pages/Telos'
import Voyage from './pages/Voyage'
import Logbook from './pages/Logbook'

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/" element={<Harbor />} />
        <Route path="/telos" element={<Telos />} />
        <Route path="/voyage/:id" element={<Voyage />} />
        <Route path="/logbook" element={<Logbook />} />
      </Route>
    </Routes>
  )
}
