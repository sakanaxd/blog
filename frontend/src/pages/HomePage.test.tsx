import { screen } from '@testing-library/react'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { renderApp } from '../test/renderApp'
import { server } from '../test/server'

describe('Home page', () => {
  it('shows that the backend is up loaded from the API', async () => {
    // Shape matches the backend's GET /api/health (see HealthApiTest).
    server.use(
      http.get('/api/health', () =>
        HttpResponse.json({ time: '2026-01-01T09:05:00Z', schemaVersion: '1' }),
      ),
    )

    renderApp('/')

    expect(await screen.findByText(/backend: up/i)).toBeInTheDocument()
    expect(screen.getByText(/schema version 1/i)).toBeInTheDocument()
  })

  it('says so when the backend cannot be reached', async () => {
    server.use(http.get('/api/health', () => HttpResponse.error()))

    renderApp('/')

    expect(await screen.findByText(/backend unreachable/i)).toBeInTheDocument()
  })
})
