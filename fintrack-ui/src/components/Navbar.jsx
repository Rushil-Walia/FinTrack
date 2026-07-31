import React from 'react'
import { useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useTheme } from '../context/ThemeContext'

const PAGE_TITLES = {
  '/dashboard':    { title: 'Dashboard',    subtitle: 'Overview of your financial activity' },
  '/accounts':     { title: 'Accounts',     subtitle: 'Manage your bank accounts' },
  '/transactions': { title: 'Transactions', subtitle: 'View transaction history' },
  '/transfer':     { title: 'Fund Transfer', subtitle: 'Send money between accounts' },
  '/loans':        { title: 'Loans',        subtitle: 'Manage loans & EMI calculator' },
}

/**
 * Navbar — fixed top bar with page title and user info.
 */
export default function Navbar() {
  const { pathname } = useLocation()
  const { user }     = useAuth()
  const { theme, toggleTheme } = useTheme()

  const page = PAGE_TITLES[pathname] || { title: 'FinTrack', subtitle: '' }
  const initials = (user?.fullName || user?.username || 'U')
    .split(' ').map(w => w[0]).join('').toUpperCase().slice(0, 2)

  return (
    <header className="navbar" id="main-navbar">
      <div className="navbar-left">
        <div>
          <div className="navbar-title">{page.title}</div>
          {page.subtitle && (
            <div className="navbar-subtitle">{page.subtitle}</div>
          )}
        </div>
      </div>

      <div className="navbar-right">
        {/* Theme toggle */}
        <button
          id="theme-toggle-btn"
          className="btn btn-ghost btn-sm btn-icon"
          onClick={toggleTheme}
          title={`Switch to ${theme === 'dark' ? 'light' : 'dark'} mode`}
        >
          {theme === 'dark' ? '☀️' : '🌙'}
        </button>

        {/* Notification bell */}
        <button className="btn btn-ghost btn-sm btn-icon" title="Notifications">
          🔔
        </button>

        {/* Avatar */}
        <div className="navbar-avatar" title={user?.username}>
          {initials}
        </div>
      </div>
    </header>
  )
}
