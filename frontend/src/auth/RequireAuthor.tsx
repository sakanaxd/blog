import { useEffect, useState } from 'react'
import { Navigate, useLocation } from 'react-router'
import { fetchMe, type Me } from '../api/auth'
import { AdminLayout } from './AdminLayout'
import type { LoginRedirectState } from './loginRedirect'

type State =
  | { kind: 'checking' }
  | { kind: 'author'; me: Me }
  | { kind: 'notAuthor' }
  | { kind: 'loggedOut' }
  | { kind: 'failed' }

/**
 * Guards the admin routes: renders them for the logged-in Author, sends anyone not logged in to
 * the login page (remembering where they were going), and turns away other accounts.
 */
export function RequireAuthor() {
  const location = useLocation()
  const [state, setState] = useState<State>({ kind: 'checking' })

  useEffect(() => {
    const controller = new AbortController()
    fetchMe(controller.signal)
      .then((me) => {
        if (!me) setState({ kind: 'loggedOut' })
        else if (me.role === 'AUTHOR') setState({ kind: 'author', me })
        else setState({ kind: 'notAuthor' })
      })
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
    case 'notAuthor':
      return <p role="alert">Only the Author can see this page.</p>
    case 'loggedOut': {
      const redirect: LoginRedirectState = { from: location.pathname }
      return <Navigate to="/login" replace state={redirect} />
    }
    case 'author':
      return <AdminLayout me={state.me} />
  }
}
