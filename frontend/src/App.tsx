import { useEffect, useState } from 'react'

type Health = { status: string; service: string }

export default function App() {
  const [health, setHealth] = useState<Health | null>(null)
  const [error, setError] = useState('')

  useEffect(() => {
    fetch('/api/health')
      .then((response) => {
        if (!response.ok) throw new Error(`API returned ${response.status}`)
        return response.json() as Promise<Health>
      })
      .then(setHealth)
      .catch((reason: Error) => setError(reason.message))
  }, [])

  return (
    <main className="page">
      <section className="panel">
        <p className="eyebrow">REPAIR OPERATIONS</p>
        <h1>Repair Eligibility Platform</h1>
        <p className="intro">
          Starter workspace for validating repair coverage, plan validity, and brand responsibility.
        </p>
        <div className="status">
          <span className={`dot ${health ? 'online' : ''}`} />
          <div>
            <strong>Backend connection</strong>
            <p>{health ? `${health.status} — ${health.service}` : error || 'Checking API…'}</p>
          </div>
        </div>
        <p className="note">Business eligibility rules will be added after the BRD and plan terms are confirmed.</p>
      </section>
    </main>
  )
}
