import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import { fakeAuthBackend } from '../test/fakeAuthBackend'
import { renderApp } from '../test/renderApp'
import { server } from '../test/server'

async function logIn(username: string, password: string) {
  const user = userEvent.setup()
  await user.type(await screen.findByLabelText(/username/i), username)
  await user.type(screen.getByLabelText(/password/i), password)
  await user.click(screen.getByRole('button', { name: /log in/i }))
}

describe('Author login', () => {
  it('sends anyone not logged in from an admin page to the login page', async () => {
    server.use(...fakeAuthBackend({ loggedIn: false }))

    renderApp('/admin')

    expect(await screen.findByRole('heading', { name: /log in/i })).toBeInTheDocument()
  })

  it('takes the Author to the admin page they asked for after logging in', async () => {
    server.use(...fakeAuthBackend({ loggedIn: false }))
    renderApp('/admin')

    await logIn('author', 'secret')

    expect(await screen.findByRole('heading', { name: /admin/i })).toBeInTheDocument()
    expect(screen.getByText(/logged in as author/i)).toBeInTheDocument()
  })

  it('says so when the credentials are wrong, and stays on the login page', async () => {
    server.use(...fakeAuthBackend({ loggedIn: false }))
    renderApp('/login')

    await logIn('author', 'wrong')

    expect(await screen.findByRole('alert')).toHaveTextContent(/wrong username or password/i)
    expect(screen.getByRole('heading', { name: /log in/i })).toBeInTheDocument()
  })

  it('shows the admin page straight away when already logged in', async () => {
    server.use(...fakeAuthBackend({ loggedIn: true }))

    renderApp('/admin')

    expect(await screen.findByText(/logged in as author/i)).toBeInTheDocument()
  })

  it('keeps a logged-in account that is not the Author out of admin pages', async () => {
    server.use(...fakeAuthBackend({ loggedIn: true, role: 'COMMENTER' }))

    renderApp('/admin')

    expect(await screen.findByRole('alert')).toHaveTextContent(/only the author/i)
    expect(screen.queryByRole('heading', { name: /admin/i })).not.toBeInTheDocument()
  })

  it('logs the Author out and back to the login page', async () => {
    server.use(...fakeAuthBackend({ loggedIn: true }))
    renderApp('/admin')
    const user = userEvent.setup()

    await user.click(await screen.findByRole('button', { name: /log out/i }))

    expect(await screen.findByRole('heading', { name: /log in/i })).toBeInTheDocument()
  })
})
