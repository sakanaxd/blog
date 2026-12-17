import { setupServer } from 'msw/node'

/** Fake HTTP layer for page tests. Each test registers the handlers it needs with server.use(). */
export const server = setupServer()
