const VOYAGE_YEARS = 90

export default function VoyageBar({ age }: { age: number | null }) {
  if (age === null) {
    return (
      <div className="voyage-bar card">
        <p>Set your birth date below to see your place on the voyage.</p>
      </div>
    )
  }

  const fraction = Math.min(Math.max(age / VOYAGE_YEARS, 0), 1)

  return (
    <div className="voyage-bar card">
      <p className="voyage-bar-label">
        You are <strong>{age}</strong> years into a {VOYAGE_YEARS}-year voyage.
      </p>
      <div className="voyage-bar-track">
        <div className="voyage-bar-fill" style={{ width: `${fraction * 100}%` }} />
        <div className="voyage-bar-boat" style={{ left: `${fraction * 100}%` }} aria-hidden="true">
          ⛵
        </div>
      </div>
      <div className="voyage-bar-ends">
        <span>Departure</span>
        <span>Harbor's end</span>
      </div>
    </div>
  )
}
