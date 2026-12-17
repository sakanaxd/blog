import { useEffect, useState } from 'react'
import { Navigate, Outlet, useLocation } from 'react-router'
import { fetchMe, type Me } from '../api/auth'

type State = { kind: 'checking' } | { kind: 'author'; me: Me } | { kind: 'loggedOut' } | { kind: 'failed' }

/**
 * Guards the admin routes: renders them for the logged-in Author, and sends anyone else to the
 * login page, remembering where they were going. Child routes read the account with
 * useOutletContext<Me>().
 */
export function RequireAuthor() {
  const location = useLocation()
  const [state, setState] = useState<State>({ kind: 'checking' })

  useEffect(() => {
    const controller = new AbortController()
    fetchMe(controller.signal)
      .then((me) => setState(me ? { kind: 'author', me } : { kind: 'loggedOut' }))
      .catch(() => {
        if (!controller.signal.aborted) setState({ kind: 'failed' })
      })
    return () => controller.abort()
  }, [])

  switch (state.kind) {
    case 'checking':
      return <p>Checking login…</p>
    case 'failed':
      return <p role="alert">Couldn't check your login. Try reloading the page.</p>
    case 'loggedOut':
      return <Navigate to="/login" replace state={{ from: location.pathname }} />
    case 'author':
      return <Outlet context={state.me} />
  }
}
