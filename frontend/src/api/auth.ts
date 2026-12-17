import { fetchWithCsrf } from './csrf'

/** Who is logged in. Only the Author exists in v1; Commenters arrive with Comments. */
export type Me = {
  username: string
  role: 'AUTHOR' | 'COMMENTER'
}

/** The logged-in account, or null when nobody is logged in. */
export async function fetchMe(signal?: AbortSignal): Promise<Me | null> {
  return meOrNullOn401(await fetch('/api/auth/me', { signal }), 'GET /api/auth/me')
}

/** Logs in, returning the account, or null when the credentials are wrong. */
export async function logIn(username: string, password: string): Promise<Me | null> {
  const response = await fetchWithCsrf('/api/auth/login', {
    method: 'POST',
    body: new URLSearchParams({ username, password }),
  })
  return meOrNullOn401(response, 'POST /api/auth/login')
}

export async function logOut(): Promise<void> {
  const response = await fetchWithCsrf('/api/auth/logout', { method: 'POST' })
  if (!response.ok) throw new Error(`POST /api/auth/logout failed: ${response.status}`)
}

async function meOrNullOn401(response: Response, what: string): Promise<Me | null> {
  if (response.status === 401) return null
  if (!response.ok) throw new Error(`${what} failed: ${response.status}`)
  return response.json()
}
