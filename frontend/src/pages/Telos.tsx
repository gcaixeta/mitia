import { useEffect, useState, type FormEvent } from 'react'
import { api, type TelosDto, type TelosHorizon, type TelosStatus } from '../api'

const HORIZONS: { key: TelosHorizon; label: string }[] = [
  { key: 'SHORT', label: 'This season' },
  { key: 'LONG', label: 'Coming years' },
  { key: 'LIFE', label: 'The whole voyage' },
]

export default function Telos() {
  const [telos, setTelos] = useState<TelosDto[]>([])
  const [loading, setLoading] = useState(true)

  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [horizon, setHorizon] = useState<TelosHorizon>('SHORT')
  const [creating, setCreating] = useState(false)

  useEffect(() => {
    api.listTelos().then((t) => {
      setTelos(t)
      setLoading(false)
    })
  }, [])

  async function createTelos(e: FormEvent) {
    e.preventDefault()
    if (!title.trim()) return
    setCreating(true)
    try {
      const created = await api.createTelos({ title: title.trim(), description: description.trim() || null, horizon })
      setTelos((prev) => [created, ...prev])
      setTitle('')
      setDescription('')
    } finally {
      setCreating(false)
    }
  }

  async function changeStatus(t: TelosDto, status: TelosStatus) {
    const updated = await api.updateTelos(t.id, {
      title: t.title,
      description: t.description,
      horizon: t.horizon,
      status,
    })
    setTelos((prev) => prev.map((x) => (x.id === t.id ? updated : x)))
  }

  async function removeTelos(id: number) {
    await api.deleteTelos(id)
    setTelos((prev) => prev.filter((t) => t.id !== id))
  }

  if (loading) return <p>Reading the star charts…</p>

  return (
    <div className="page">
      <h1>Telos</h1>
      <p className="subtitle">τέλος — the purpose you are steering toward.</p>

      <form className="telos-form" onSubmit={createTelos}>
        <input
          type="text"
          placeholder="A goal worth steering for…"
          value={title}
          onChange={(e) => setTitle(e.target.value)}
        />
        <textarea
          placeholder="Description (optional)"
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          rows={1}
        />
        <select value={horizon} onChange={(e) => setHorizon(e.target.value as TelosHorizon)}>
          {HORIZONS.map((h) => (
            <option key={h.key} value={h.key}>
              {h.label}
            </option>
          ))}
        </select>
        <button className="btn" type="submit" disabled={creating}>
          Add
        </button>
      </form>

      {HORIZONS.map((h) => {
        const group = telos.filter((t) => t.horizon === h.key)
        if (group.length === 0) return null
        return (
          <section className="telos-group" key={h.key}>
            <h2>{h.label}</h2>
            {group.map((t) => (
              <div className={`card telos-card telos-status-${t.status.toLowerCase()}`} key={t.id}>
                <div className="telos-card-body">
                  <div className="telos-card-title">{t.title}</div>
                  {t.description && <p className="muted">{t.description}</p>}
                </div>
                <div className="telos-card-actions">
                  <select value={t.status} onChange={(e) => changeStatus(t, e.target.value as TelosStatus)}>
                    <option value="ACTIVE">Active</option>
                    <option value="ACHIEVED">Achieved</option>
                    <option value="ABANDONED">Abandoned</option>
                  </select>
                  <button className="btn danger" onClick={() => removeTelos(t.id)}>
                    Remove
                  </button>
                </div>
              </div>
            ))}
          </section>
        )
      })}

      {telos.length === 0 && <p className="muted">No goals charted yet. Add your first above.</p>}
    </div>
  )
}
