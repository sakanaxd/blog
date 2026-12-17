export type Status = {
  status: string
  time: string
  schemaVersion: string | null
}

export async function fetchStatus(signal?: AbortSignal): Promise<Status> {
  const response = await fetch('/api/status', { signal })
  if (!response.ok) throw new Error(`GET /api/status failed: ${response.status}`)
  return response.json()
}
