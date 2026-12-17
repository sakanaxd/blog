import { render, screen } from '@testing-library/react'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import App from './App'
import { server } from './test/server'

describe('App', () => {
  it('shows the backend status loaded from the API', async () => {
    // Shape matches the backend's GET /api/status (see StatusApiTest).
    server.use(
      http.get('/api/status', () =>
        HttpResponse.json({ status: 'ok', time: '2026-01-01T09:05:00Z', schemaVersion: '1' }),
      ),
    )

    render(<App />)

    expect(await screen.findByText(/backend: ok/i)).toBeInTheDocument()
    expect(screen.getByText(/schema version 1/i)).toBeInTheDocument()
  })

  it('says so when the backend cannot be reached', async () => {
    server.use(http.get('/api/status', () => HttpResponse.error()))

    render(<App />)

    expect(await screen.findByText(/backend unreachable/i)).toBeInTheDocument()
  })
})
