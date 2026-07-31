import React, { useState } from 'react'
import { useNavigate, useLocation } from 'react-router-dom'
import { authApi } from '../services/api'
import { useAuth } from '../context/AuthContext'

/**
 * LoginPage — JWT authentication entry point.
 * Supports both login and registration with form validation.
 */
export default function LoginPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const { login } = useAuth()

  const [mode, setMode] = useState('login') // 'login' | 'register'
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [form, setForm] = useState({
    username: '', password: '', fullName: '', email: '', confirmPassword: ''
  })

  const from = location.state?.from?.pathname || '/dashboard'

  const handleChange = e => {
    setForm(p => ({ ...p, [e.target.name]: e.target.value }))
    setError('')
  }

  const handleSubmit = async e => {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      if (mode === 'login') {
        const { data } = await authApi.login({
          username: form.username,
          password: form.password,
        })
        login({ username: data.username, fullName: data.fullName, role: data.role }, data.token)
        navigate(from, { replace: true })
      } else {
        if (form.password !== form.confirmPassword) {
          setError('Passwords do not match')
          setLoading(false)
          return
        }
        const { data } = await authApi.register({
          username: form.username,
          password: form.password,
          fullName: form.fullName,
          email: form.email,
        })
        login({ username: data.username, fullName: data.fullName, role: data.role }, data.token)
        navigate('/dashboard', { replace: true })
      }
    } catch (err) {
      setError(err.response?.data?.error || 'Something went wrong. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-bg">
      <div className="login-card">
        {/* Logo */}
        <div className="login-logo">
          <div className="login-logo-icon">💎</div>
          <h1 className="login-title text-gradient">FinTrack</h1>
          <p className="login-subtitle">
            {mode === 'login' ? 'Sign in to your account' : 'Create your account'}
          </p>
        </div>

        {/* Error Alert */}
        {error && (
          <div className="alert alert-error mb-4" id="login-error-alert">
            ⚠️ {error}
          </div>
        )}

        {/* Form */}
        <form onSubmit={handleSubmit} id="login-form" noValidate>
          {mode === 'register' && (
            <>
              <div className="form-group">
                <label className="form-label" htmlFor="fullName">Full Name</label>
                <input
                  id="fullName"
                  name="fullName"
                  type="text"
                  className="form-input"
                  placeholder="Alice Johnson"
                  value={form.fullName}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group">
                <label className="form-label" htmlFor="email">Email Address</label>
                <input
                  id="email"
                  name="email"
                  type="email"
                  className="form-input"
                  placeholder="alice@example.com"
                  value={form.email}
                  onChange={handleChange}
                  required
                />
              </div>
            </>
          )}

          <div className="form-group">
            <label className="form-label" htmlFor="username">Username</label>
            <input
              id="username"
              name="username"
              type="text"
              className="form-input"
              placeholder="Enter your username"
              value={form.username}
              onChange={handleChange}
              required
              autoComplete="username"
            />
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="password">Password</label>
            <input
              id="password"
              name="password"
              type="password"
              className="form-input"
              placeholder="Enter your password"
              value={form.password}
              onChange={handleChange}
              required
              autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
            />
          </div>

          {mode === 'register' && (
            <div className="form-group">
              <label className="form-label" htmlFor="confirmPassword">Confirm Password</label>
              <input
                id="confirmPassword"
                name="confirmPassword"
                type="password"
                className="form-input"
                placeholder="Re-enter your password"
                value={form.confirmPassword}
                onChange={handleChange}
                required
                autoComplete="new-password"
              />
            </div>
          )}

          <button
            id="login-submit-btn"
            type="submit"
            className="btn btn-primary btn-full btn-lg"
            disabled={loading}
            style={{ marginTop: 'var(--space-2)' }}
          >
            {loading
              ? <><span className="spinner spinner-sm" />  Processing…</>
              : mode === 'login' ? '🔓 Sign In' : '✨ Create Account'
            }
          </button>
        </form>

        {/* Toggle mode */}
        <div className="divider-text" style={{ marginTop: 'var(--space-6)' }}>
          {mode === 'login' ? "Don't have an account?" : 'Already have an account?'}
        </div>
        <button
          id="toggle-mode-btn"
          className="btn btn-secondary btn-full"
          style={{ marginTop: 'var(--space-3)' }}
          onClick={() => { setMode(m => m === 'login' ? 'register' : 'login'); setError('') }}
        >
          {mode === 'login' ? '✨ Create Account' : '🔓 Sign In Instead'}
        </button>

        {/* Demo Hint */}
        {mode === 'login' && (
          <div style={{ marginTop: 'var(--space-5)', padding: 'var(--space-4)', background: 'rgba(59,130,246,0.06)', borderRadius: 'var(--radius-md)', border: '1px solid rgba(59,130,246,0.15)' }}>
            <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', textAlign: 'center' }}>
              <strong style={{ color: 'var(--color-primary)' }}>Demo:</strong> admin / admin123 &nbsp;|&nbsp; user / user123
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
