import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, type LogbookEntryDto } from '../api'

export default function Logbook() {
  const [entries, setEntries] = useState<LogbookEntryDto[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api.listLogbook().then((e) => {
      setEntries(e)
      setLoading(false)
    })
  }, [])

  if (loading) return <p>Reading the logbook…</p>

  return (
    <div className="page">
      <h1>Logbook</h1>
      <p className="subtitle">English notes gathered along the way.</p>

      {entries.length === 0 ? (
        <p className="muted">No entries yet — the logbook is blank pages waiting for a voyage.</p>
      ) : (
        entries.map((e) => (
          <div className="card logbook-entry" key={e.id}>
            <div className="original">{e.original}</div>
            <div className="corrected">{e.corrected}</div>
            {e.explanation && <p className="explanation">{e.explanation}</p>}
            <p className="meta muted">
              {new Date(e.createdAt).toLocaleString()} · <Link to={`/voyage/${e.voyageId}`}>voyage #{e.voyageId}</Link>
            </p>
          </div>
        ))
      )}
    </div>
  )
}
