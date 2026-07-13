import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api, type ProfileDto, type VoyageDto, type TelosDto } from '../api'
import VoyageBar from '../components/VoyageBar'

export default function Harbor() {
  const navigate = useNavigate()
  const [profile, setProfile] = useState<ProfileDto | null>(null)
  const [voyages, setVoyages] = useState<VoyageDto[]>([])
  const [telos, setTelos] = useState<TelosDto[]>([])
  const [loading, setLoading] = useState(true)
  const [starting, setStarting] = useState(false)

  const [name, setName] = useState('')
  const [birthDate, setBirthDate] = useState('')
  const [savingProfile, setSavingProfile] = useState(false)

  useEffect(() => {
    Promise.all([api.getProfile(), api.listVoyages(), api.listTelos()])
      .then(([p, v, t]) => {
        setProfile(p)
        setName(p.name ?? '')
        setBirthDate(p.birthDate ?? '')
        setVoyages(v)
        setTelos(t)
      })
      .finally(() => setLoading(false))
  }, [])

  async function startVoyage() {
    setStarting(true)
    try {
      const voyage = await api.createVoyage()
      navigate(`/voyage/${voyage.id}`)
    } finally {
      setStarting(false)
    }
  }

  async function saveProfile(e: FormEvent) {
    e.preventDefault()
    setSavingProfile(true)
    try {
      const updated = await api.updateProfile({ name: name || null, birthDate: birthDate || null })
      setProfile(updated)
    } finally {
      setSavingProfile(false)
    }
  }

  const activeTelos = telos.filter((t) => t.status === 'ACTIVE')

  if (loading) return <p>Charting the harbor…</p>

  return (
    <div className="page harbor">
      <h1>The Harbor</h1>
      <p className="subtitle">Every conversation is a voyage. Every goal, a star to steer by.</p>

      <VoyageBar age={profile?.age ?? null} />

      <form className="profile-form" onSubmit={saveProfile}>
        <div className="field">
          <label htmlFor="name">Name</label>
          <input id="name" type="text" value={name} onChange={(e) => setName(e.target.value)} placeholder="Your name" />
        </div>
        <div className="field">
          <label htmlFor="birthDate">Birth date</label>
          <input
            id="birthDate"
            type="date"
            value={birthDate}
            onChange={(e) => setBirthDate(e.target.value)}
          />
        </div>
        <button className="btn secondary" type="submit" disabled={savingProfile}>
          {savingProfile ? 'Saving…' : 'Save'}
        </button>
      </form>

      <section className="harbor-actions">
        <button className="btn" onClick={startVoyage} disabled={starting}>
          {starting ? 'Casting off…' : 'Set sail on a new voyage'}
        </button>
      </section>

      <div className="harbor-grid">
        <section className="card">
          <h2>Recent voyages</h2>
          {voyages.length === 0 ? (
            <p className="muted">No voyages yet — the harbor is quiet.</p>
          ) : (
            <ul className="voyage-list">
              {voyages.slice(0, 6).map((v) => (
                <li key={v.id}>
                  <Link to={`/voyage/${v.id}`}>{v.title}</Link>
                  <span className="muted"> · {new Date(v.createdAt).toLocaleDateString()}</span>
                </li>
              ))}
            </ul>
          )}
        </section>

        <section className="card">
          <h2>Telos</h2>
          {activeTelos.length === 0 ? (
            <p className="muted">No active goals set.</p>
          ) : (
            <ul className="telos-list">
              {activeTelos.slice(0, 6).map((t) => (
                <li key={t.id}>
                  <span className={`horizon-badge horizon-${t.horizon.toLowerCase()}`}>{t.horizon}</span>
                  {t.title}
                </li>
              ))}
            </ul>
          )}
          <Link to="/telos" className="btn secondary">
            Manage telos
          </Link>
        </section>
      </div>
    </div>
  )
}
