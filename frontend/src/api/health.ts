/** Response of the backend's GET /api/health. A 200 means the backend is up. */
export type Health = {
  time: string
  schemaVersion: string | null
}

export async function fetchHealth(signal?: AbortSignal): Promise<Health> {
  const response = await fetch('/api/health', { signal })
  if (!response.ok) throw new Error(`GET /api/health failed: ${response.status}`)
  return response.json()
}
