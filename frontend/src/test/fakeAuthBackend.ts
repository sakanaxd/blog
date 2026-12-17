import { http, HttpResponse } from 'msw'

/**
 * MSW handlers that behave like the backend's /api/auth endpoints (see AuthApiTest): one Author,
 * a session, and a CSRF token that changes on login and must be sent on every POST.
 */
export function fakeAuthBackend({ loggedIn = false } = {}) {
  const author = { username: 'author', password: 'secret' }
  let session = loggedIn
  let csrfToken = 'token-1'
  const csrfMissing = (request: Request) => request.headers.get('X-CSRF-TOKEN') !== csrfToken

  return [
    http.get('/api/auth/csrf', () => HttpResponse.json({ headerName: 'X-CSRF-TOKEN', token: csrfToken })),
    http.get('/api/auth/me', () =>
      session
        ? HttpResponse.json({ username: author.username, role: 'AUTHOR' })
        : new HttpResponse(null, { status: 401 }),
    ),
    http.post('/api/auth/login', async ({ request }) => {
      if (csrfMissing(request)) return new HttpResponse(null, { status: 403 })
      const form = new URLSearchParams(await request.text())
      if (form.get('username') !== author.username || form.get('password') !== author.password) {
        return new HttpResponse(null, { status: 401 })
      }
      session = true
      csrfToken = 'token-2'
      return HttpResponse.json({ username: author.username, role: 'AUTHOR' })
    }),
    http.post('/api/auth/logout', ({ request }) => {
      if (csrfMissing(request)) return new HttpResponse(null, { status: 403 })
      session = false
      return new HttpResponse(null, { status: 204 })
    }),
  ]
}
