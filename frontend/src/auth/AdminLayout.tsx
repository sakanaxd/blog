import { useState } from 'react'
import { Outlet, useNavigate } from 'react-router'
import { logOut, type Me } from '../api/auth'

/** Frame for every admin page: who is logged in and a logout control. Pages read `me` with useOutletContext<Me>(). */
export function AdminLayout({ me }: { me: Me }) {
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
    <>
      <header>
        <p>Logged in as {me.username}</p>
        <button type="button" onClick={handleLogOut}>
          Log out
        </button>
        {error && <p role="alert">{error}</p>}
      </header>
      <Outlet context={me} />
    </>
  )
}
