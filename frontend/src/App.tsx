import { useEffect, useState } from 'react'
import { fetchStatus, type Status } from './api/status'

type State = { kind: 'loading' } | { kind: 'ok'; status: Status } | { kind: 'error' }

function App() {
  const [state, setState] = useState<State>({ kind: 'loading' })

  useEffect(() => {
    const controller = new AbortController()
    fetchStatus(controller.signal)
      .then((status) => setState({ kind: 'ok', status }))
      .catch(() => {
        if (!controller.signal.aborted) setState({ kind: 'error' })
      })
    return () => controller.abort()
  }, [])

  return (
    <main>
      <h1>Blog</h1>
      {state.kind === 'loading' && <p>Checking backend…</p>}
      {state.kind === 'ok' && (
        <>
          <p>Backend: {state.status.status}</p>
          <p>
            Schema version {state.status.schemaVersion ?? 'none'} · server time{' '}
            {new Date(state.status.time).toLocaleString()}
          </p>
        </>
      )}
      {state.kind === 'error' && <p role="alert">Backend unreachable</p>}
    </main>
  )
}

export default App
