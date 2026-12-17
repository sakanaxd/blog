import { Route, Routes } from 'react-router'
import { RequireAuthor } from './auth/RequireAuthor'
import { AdminHomePage } from './pages/AdminHomePage'
import { HomePage } from './pages/HomePage'
import { LoginPage } from './pages/LoginPage'

function App() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/admin" element={<RequireAuthor />}>
        <Route index element={<AdminHomePage />} />
      </Route>
    </Routes>
  )
}

export default App
