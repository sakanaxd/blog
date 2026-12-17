import { fetchWithCsrf } from './csrf'

/** Who is logged in. Only the Author can log in in v1. */
export type Me = {
  username: string
  role: 'AUTHOR'
}

/** The logged-in account, or null when nobody is logged in. */
export async function fetchMe(signal?: AbortSignal): Promise<Me | null> {
  const response = await fetch('/api/auth/me', { signal })
  if (response.status === 401) return null
  if (!response.ok) throw new Error(`GET /api/auth/me failed: ${response.status}`)
  return response.json()
}

/** Logs in, returning the account, or null when the credentials are wrong. */
export async function logIn(username: string, password: string): Promise<Me | null> {
  const response = await fetchWithCsrf('/api/auth/login', {
    method: 'POST',
    body: new URLSearchParams({ username, password }),
  })
  if (response.status === 401) return null
  if (!response.ok) throw new Error(`POST /api/auth/login failed: ${response.status}`)
  return response.json()
}

export async function logOut(): Promise<void> {
  const response = await fetchWithCsrf('/api/auth/logout', { method: 'POST' })
  if (!response.ok) throw new Error(`POST /api/auth/logout failed: ${response.status}`)
}
