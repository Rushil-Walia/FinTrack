import React from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const NAV_ITEMS = [
  { to: '/dashboard',    icon: '📊', label: 'Dashboard' },
  { to: '/accounts',     icon: '🏦', label: 'Accounts' },
  { to: '/transactions', icon: '💸', label: 'Transactions' },
  { to: '/transfer',     icon: '🔄', label: 'Transfer' },
  { to: '/loans',        icon: '📋', label: 'Loans' },
]

/**
 * Sidebar — fixed left navigation.
 * Uses NavLink with active styling for current route highlighting.
 */
export default function Sidebar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <aside className="sidebar">
      {/* Logo */}
      <NavLink to="/dashboard" className="sidebar-logo">
        <div className="sidebar-logo-icon">💎</div>
        <span className="sidebar-logo-text">FinTrack</span>
      </NavLink>

      {/* Navigation */}
      <nav className="sidebar-nav">
        <div className="sidebar-section">
          <div className="sidebar-section-label">Main Menu</div>
          {NAV_ITEMS.map(({ to, icon, label }) => (
            <NavLink
              key={to}
              to={to}
              className={({ isActive }) =>
                `sidebar-link${isActive ? ' active' : ''}`
              }
            >
              <span className="sidebar-link-icon">{icon}</span>
              <span>{label}</span>
            </NavLink>
          ))}
        </div>

        <div className="sidebar-section">
          <div className="sidebar-section-label">Account</div>
          <div className="sidebar-link" style={{ cursor: 'default' }}>
            <span className="sidebar-link-icon">👤</span>
            <span style={{ overflow: 'hidden', textOverflow: 'ellipsis' }}>
              {user?.fullName || user?.username || 'User'}
            </span>
          </div>
          <div className="sidebar-link" style={{ cursor: 'default', fontSize: '0.8rem' }}>
            <span className="sidebar-link-icon">🔑</span>
            <span className="badge badge-purple" style={{ fontSize: '0.65rem' }}>
              {user?.role?.replace('ROLE_', '') || 'USER'}
            </span>
          </div>
        </div>
      </nav>

      {/* Footer / Logout */}
      <div className="sidebar-footer">
        <button className="sidebar-link" onClick={handleLogout} style={{ color: '#ef4444' }}>
          <span className="sidebar-link-icon">🚪</span>
          <span>Logout</span>
        </button>
      </div>
    </aside>
  )
}
