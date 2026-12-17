/** Router state the admin guard hands to the login page: where to go once logged in. */
export type LoginRedirectState = { from: string }

export function loginRedirectTarget(state: unknown): string {
  return (state as Partial<LoginRedirectState> | null)?.from ?? '/admin'
}
