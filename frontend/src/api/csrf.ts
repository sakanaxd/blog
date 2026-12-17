/**
 * fetch() for state-changing requests: first asks the backend for the current CSRF token, then
 * sends it in the header the backend names. The token changes on login, so it is fetched each time.
 */
export async function fetchWithCsrf(path: string, init: RequestInit = {}): Promise<Response> {
  const csrfResponse = await fetch('/api/auth/csrf')
  if (!csrfResponse.ok) throw new Error(`GET /api/auth/csrf failed: ${csrfResponse.status}`)
  const { headerName, token } = (await csrfResponse.json()) as { headerName: string; token: string }
  const headers = new Headers(init.headers)
  headers.set(headerName, token)
  return fetch(path, { ...init, headers })
}
