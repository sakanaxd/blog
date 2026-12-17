import { http, HttpResponse } from 'msw'

/**
 * MSW handlers that behave like the backend's /api/auth endpoints (see AuthApiTest): one account
 * (the Author unless `role` says otherwise), a session, and a CSRF token that changes on login and must be sent on every POST.
 */
export function fakeAuthBackend({ loggedIn = false, role = 'AUTHOR' } = {}) {
  const author = { username: 'author', password: 'secret' }
  let authorLoggedIn = loggedIn
  let csrfToken = 'token-1'
  const me = () => HttpResponse.json({ username: author.username, role })
  const csrfInvalid = (request: Request) => request.headers.get('X-CSRF-TOKEN') !== csrfToken

  return [
    http.get('/api/auth/csrf', () => HttpResponse.json({ headerName: 'X-CSRF-TOKEN', token: csrfToken })),
    http.get('/api/auth/me', () => (authorLoggedIn ? me() : new HttpResponse(null, { status: 401 }))),
    http.post('/api/auth/login', async ({ request }) => {
      if (csrfInvalid(request)) return new HttpResponse(null, { status: 403 })
      const form = new URLSearchParams(await request.text())
      if (form.get('username') !== author.username || form.get('password') !== author.password) {
        return new HttpResponse(null, { status: 401 })
      }
      authorLoggedIn = true
      csrfToken = 'token-2'
      return me()
    }),
    http.post('/api/auth/logout', ({ request }) => {
      if (csrfInvalid(request)) return new HttpResponse(null, { status: 403 })
      authorLoggedIn = false
      return new HttpResponse(null, { status: 204 })
    }),
  ]
}
