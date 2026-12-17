import { useState } from 'react'
import { useNavigate, useOutletContext } from 'react-router'
import { logOut, type Me } from '../api/auth'

export function AdminHomePage() {
  const me = useOutletContext<Me>()
  const navigate = useNavigate()
  const [error, setError] = useState<string | null>(null)

  async function handleLogOut() {
    try {
      await logOut()
      navigate('/login', { replace: true })
    } catch {
      setError("Couldn't log out. Try again.")
    }
  }

  return (
    <main>
      <h1>Admin</h1>
      <p>Logged in as {me.username}</p>
      {error && <p role="alert">{error}</p>}
      <button type="button" onClick={handleLogOut}>
        Log out
      </button>
    </main>
  )
}
