import { useState, type FormEvent } from 'react'
import { useLocation, useNavigate } from 'react-router'
import { logIn } from '../api/auth'
import { loginRedirectTarget } from '../auth/loginRedirect'

export function LoginPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setSubmitting(true)
    setError(null)
    try {
      const me = await logIn(String(form.get('username')), String(form.get('password')))
      if (me) {
        navigate(loginRedirectTarget(location.state), { replace: true })
        return
      }
      setError('Wrong username or password.')
    } catch {
      setError("Couldn't log in. Try again.")
    }
    setSubmitting(false)
  }

  return (
    <main>
      <h1>Log in</h1>
      <form onSubmit={handleSubmit}>
        <p>
          <label>
            Username <input name="username" autoComplete="username" required />
          </label>
        </p>
        <p>
          <label>
            Password <input name="password" type="password" autoComplete="current-password" required />
          </label>
        </p>
        {error && <p role="alert">{error}</p>}
        <button type="submit" disabled={submitting}>
          Log in
        </button>
      </form>
    </main>
  )
}
