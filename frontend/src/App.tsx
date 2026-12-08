
import { useEffect, useState } from 'react'

type Health = {
  status: string
  service: string
}

type CsrfResponse = {
  token: string
}

type User = {
  userId: number
  companyId: number
  fullName: string
  email: string
}
type LoginResponse = {
  message: string
  user: User
}
type Claim = {
  claimId: number
  claimNumber: string
  financialYear: string
  currentStage: string
  createdAt: string
}

export default function App() {
  const [health, setHealth] = useState<Health | null>(null)
  const [csrfToken, setCsrfToken] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [user, setUser] = useState<User | null>(null)
  const [claims, setClaims] = useState<Claim[]>([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    fetch('/api/health')
      .then((response) => {
        if (!response.ok) throw new Error('Backend unavailable')
        return response.json() as Promise<Health>
      })
      .then(setHealth)
      .catch(() => setError('Backend connection failed'))

    fetch('/api/auth/csrf', {
      credentials: 'include',
    })
      .then((response) => {
        if (!response.ok) throw new Error('Could not get CSRF token')
        return response.json() as Promise<CsrfResponse>
      })
      .then((data) => setCsrfToken(data.token))
      .catch(() => setError('Unable to initialize secure login'))
  }, [])

  async function handleLogin(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')

    if (!csrfToken) {
      setError('Security token is not ready. Please refresh the page.')
      return
    }

    setLoading(true)

    try {
      const loginResponse = await fetch('/api/auth/login', {
        method: 'POST',
        credentials: 'include',
        headers: {
          'Content-Type': 'application/json',
          'X-XSRF-TOKEN': csrfToken,
        },
        body: JSON.stringify({
          username: email,
          password,
        }),
      })

      const loginData = await loginResponse.json()

      if (!loginResponse.ok) {
        throw new Error(loginData.message || 'Login failed')
      }

      const loginResult = loginData as LoginResponse
      setUser(loginResult.user)

      const claimsResponse = await fetch('/api/claims', {
        credentials: 'include',
      })

      if (!claimsResponse.ok) {
        throw new Error('Unable to load claims')
      }

      const claimsData = (await claimsResponse.json()) as Claim[]
      setClaims(claimsData)
    } catch (reason) {
      setUser(null)
      setError(
        reason instanceof Error ? reason.message : 'Something went wrong',
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="page">
      <section className="panel">
        <p className="eyebrow">REPAIR OPERATIONS</p>
        <h1>Repair Eligibility Platform</h1>

        <div className="status">
          <span className={`dot ${health ? 'online' : ''}`} />
          <div>
            <strong>Backend connection</strong>
            <p>
              {health
                ? `${health.status} — ${health.service}`
                : 'Checking API…'}
            </p>
          </div>
        </div>

        {!user ? (
          <>
            <h2>Login</h2>
            <form onSubmit={handleLogin}>
              <label htmlFor="email">Email</label>
              <input
                id="email"
                type="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                placeholder="Enter your email"
                required
              />

              <label htmlFor="password">Password</label>
              <input
                id="password"
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                placeholder="Enter your password"
                required
              />

              <button type="submit" disabled={loading || !csrfToken}>
                {loading ? 'Please wait...' : 'Login'}
              </button>
            </form>
          </>
        ) : (
          <>
            <h2>Welcome, {user.fullName}</h2>
            <p>Email: {user.email}</p>
            <p>Company ID: {user.companyId}</p>

            <h2>Claims</h2>

            {claims.length === 0 ? (
              <p>No claims found for your company.</p>
            ) : (
              <ul>
                {claims.map((claim) => (
                  <li key={claim.claimId}>
                    <strong>{claim.claimNumber}</strong>
                    <p>Financial Year: {claim.financialYear}</p>
                    <p>Current Stage: {claim.currentStage}</p>
                  </li>
                ))}
              </ul>
            )}
          </>
        )}

        {error && <p className="note">{error}</p>}
      </section>
    </main>
  )
}
