import { useEffect, useState } from 'react'
import { fetchHealth, type Health } from './api/health'

type State = { kind: 'loading' } | { kind: 'up'; health: Health } | { kind: 'unreachable' }

function App() {
  const [state, setState] = useState<State>({ kind: 'loading' })

  useEffect(() => {
    const controller = new AbortController()
    fetchHealth(controller.signal)
      .then((health) => setState({ kind: 'up', health }))
      .catch(() => {
        if (!controller.signal.aborted) setState({ kind: 'unreachable' })
      })
    return () => controller.abort()
  }, [])

  return (
    <main>
      <h1>Blog</h1>
      {state.kind === 'loading' && <p>Checking backend…</p>}
      {state.kind === 'up' && (
        <>
          <p>Backend: up</p>
          <p>
            Schema version {state.health.schemaVersion ?? 'none'} · server time{' '}
            {new Date(state.health.time).toLocaleString()}
          </p>
        </>
      )}
      {state.kind === 'unreachable' && <p role="alert">Backend unreachable</p>}
    </main>
  )
}

export default App
