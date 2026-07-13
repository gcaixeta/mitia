import { NavLink, Outlet } from 'react-router-dom'

export default function Layout() {
  return (
    <>
      <header className="app-header">
        <div className="brand">
          <BoatMark />
          <span>Mitia</span>
        </div>
        <nav>
          <NavLink to="/" end>
            Harbor
          </NavLink>
          <NavLink to="/telos">Telos</NavLink>
          <NavLink to="/logbook">Logbook</NavLink>
        </nav>
      </header>
      <div className="key-divider" />
      <main className="app-main">
        <Outlet />
      </main>
    </>
  )
}

function BoatMark() {
  return (
    <svg width="26" height="26" viewBox="0 0 64 64" aria-hidden="true">
      <path
        d="M10 42 Q 20 38 32 42 Q 44 46 54 42"
        stroke="currentColor"
        strokeWidth="3"
        fill="none"
        strokeLinecap="round"
      />
      <path d="M16 42 L 20 26 L 44 26 L 48 42 Z" fill="currentColor" />
      <path d="M31 26 L 31 12 L 43 24 Z" fill="currentColor" opacity="0.7" />
    </svg>
  )
}
