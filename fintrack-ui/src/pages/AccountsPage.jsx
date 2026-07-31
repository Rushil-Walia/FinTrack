import React, { useState, useEffect } from 'react'
import { accountApi } from '../services/api'
import AccountCard from '../components/AccountCard'

const ACCOUNT_TYPES = ['SAVINGS', 'CURRENT']

/**
 * AccountsPage — full CRUD for bank accounts.
 * Supports opening new accounts, deposits, withdrawals, and closing.
 */
export default function AccountsPage() {
  const [accounts, setAccounts]   = useState([])
  const [loading, setLoading]     = useState(true)
  const [error, setError]         = useState('')
  const [success, setSuccess]     = useState('')
  const [showForm, setShowForm]   = useState(false)
  const [actionModal, setActionModal] = useState(null) // { type, accountId }
  const [actionAmount, setActionAmount] = useState('')
  const [form, setForm] = useState({ customerId: '', accountType: 'SAVINGS', balance: '' })

  const load = async () => {
    try {
      setLoading(true)
      const { data } = await accountApi.getAll()
      setAccounts(data || [])
    } catch {
      setError('Failed to load accounts')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const notify = (msg, isError = false) => {
    if (isError) { setError(msg); setSuccess('') }
    else { setSuccess(msg); setError('') }
    setTimeout(() => { setError(''); setSuccess('') }, 4000)
  }

  const handleOpen = async e => {
    e.preventDefault()
    try {
      await accountApi.open({
        customerId: parseInt(form.customerId),
        accountType: form.accountType,
        balance: parseFloat(form.balance) || 0,
      })
      notify('Account opened successfully! 🎉')
      setShowForm(false)
      setForm({ customerId: '', accountType: 'SAVINGS', balance: '' })
      load()
    } catch (err) {
      notify(err.response?.data?.message || 'Failed to open account', true)
    }
  }

  const handleAction = async () => {
    const amount = parseFloat(actionAmount)
    if (!amount || amount <= 0) { notify('Enter a valid positive amount', true); return }
    try {
      if (actionModal.type === 'deposit') {
        await accountApi.deposit(actionModal.accountId, amount)
        notify(`Deposited ₹${amount.toLocaleString('en-IN')} successfully 💰`)
      } else if (actionModal.type === 'withdraw') {
        await accountApi.withdraw(actionModal.accountId, amount)
        notify(`Withdrew ₹${amount.toLocaleString('en-IN')} successfully 💸`)
      }
      setActionModal(null)
      setActionAmount('')
      load()
    } catch (err) {
      notify(err.response?.data?.message || err.response?.data || 'Transaction failed', true)
    }
  }

  const handleClose = async id => {
    if (!window.confirm('Are you sure you want to close this account?')) return
    try {
      await accountApi.close(id)
      notify('Account closed')
      load()
    } catch (err) {
      notify('Failed to close account', true)
    }
  }

  if (loading) return <div className="page-wrapper"><div className="spinner-wrapper"><div className="spinner" /></div></div>

  return (
    <div className="page-wrapper" id="accounts-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Accounts</h1>
          <p className="page-subtitle">{accounts.length} account{accounts.length !== 1 ? 's' : ''} found</p>
        </div>
        <button id="open-account-btn" className="btn btn-primary" onClick={() => setShowForm(p => !p)}>
          {showForm ? '✕ Cancel' : '+ Open Account'}
        </button>
      </div>

      {error   && <div className="alert alert-error mb-6">⚠️ {error}</div>}
      {success && <div className="alert alert-success mb-6">✅ {success}</div>}

      {/* Open Account Form */}
      {showForm && (
        <div className="glass-card mb-6" id="open-account-form">
          <h3 className="section-title mb-4">Open New Account</h3>
          <form onSubmit={handleOpen}>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 'var(--space-4)' }}>
              <div className="form-group">
                <label className="form-label" htmlFor="cust-id">Customer ID</label>
                <input id="cust-id" type="number" className="form-input" placeholder="e.g. 1"
                  value={form.customerId} onChange={e => setForm(p => ({ ...p, customerId: e.target.value }))} required />
              </div>
              <div className="form-group">
                <label className="form-label" htmlFor="acc-type">Account Type</label>
                <select id="acc-type" className="form-input"
                  value={form.accountType} onChange={e => setForm(p => ({ ...p, accountType: e.target.value }))}>
                  {ACCOUNT_TYPES.map(t => <option key={t}>{t}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label" htmlFor="init-balance">Initial Balance (₹)</label>
                <input id="init-balance" type="number" min="0" step="0.01" className="form-input"
                  placeholder="0.00" value={form.balance}
                  onChange={e => setForm(p => ({ ...p, balance: e.target.value }))} />
              </div>
            </div>
            <button type="submit" className="btn btn-primary" id="open-account-submit-btn">🏦 Open Account</button>
          </form>
        </div>
      )}

      {/* Accounts List */}
      <div className="section">
        <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
          {accounts.length === 0
            ? <div className="glass-card text-center text-secondary" style={{ padding: 'var(--space-10)' }}>
                No accounts yet. Open your first account above!
              </div>
            : accounts.map(account => (
                <div key={account.id} style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-2)' }}>
                  <AccountCard account={account} />
                  {account.status === 'ACTIVE' && (
                    <div style={{ display: 'flex', gap: 'var(--space-2)', paddingLeft: 'var(--space-2)' }}>
                      <button
                        id={`deposit-btn-${account.id}`}
                        className="btn btn-secondary btn-sm"
                        onClick={() => { setActionModal({ type: 'deposit', accountId: account.id }); setActionAmount('') }}
                      >⬇️ Deposit</button>
                      <button
                        id={`withdraw-btn-${account.id}`}
                        className="btn btn-secondary btn-sm"
                        onClick={() => { setActionModal({ type: 'withdraw', accountId: account.id }); setActionAmount('') }}
                      >⬆️ Withdraw</button>
                      <button
                        id={`close-btn-${account.id}`}
                        className="btn btn-ghost btn-sm"
                        style={{ color: 'var(--color-danger)' }}
                        onClick={() => handleClose(account.id)}
                      >✕ Close</button>
                    </div>
                  )}
                </div>
              ))
          }
        </div>
      </div>

      {/* Action Modal (Deposit / Withdraw) */}
      {actionModal && (
        <div
          style={{
            position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.7)',
            display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 500,
          }}
          id="action-modal-overlay"
          onClick={e => { if (e.target === e.currentTarget) setActionModal(null) }}
        >
          <div className="glass-card gradient-border" style={{ minWidth: 340, maxWidth: 420 }}>
            <h3 className="section-title mb-4">
              {actionModal.type === 'deposit' ? '⬇️ Deposit Funds' : '⬆️ Withdraw Funds'}
            </h3>
            <div className="form-group">
              <label className="form-label" htmlFor="action-amount">
                Amount (₹)
              </label>
              <input
                id="action-amount"
                type="number"
                min="1"
                step="0.01"
                className="form-input"
                placeholder="Enter amount"
                value={actionAmount}
                onChange={e => setActionAmount(e.target.value)}
                autoFocus
              />
            </div>
            <div style={{ display: 'flex', gap: 'var(--space-3)' }}>
              <button className="btn btn-secondary flex-1" onClick={() => setActionModal(null)}>Cancel</button>
              <button
                id="confirm-action-btn"
                className="btn btn-primary flex-1"
                onClick={handleAction}
              >
                Confirm
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
