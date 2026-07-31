import React, { useState } from 'react'
import { transactionApi } from '../services/api'

/**
 * TransferPage — fund transfer between accounts with live confirmation.
 */
export default function TransferPage() {
  const [form, setForm] = useState({
    fromAccountId: '',
    toAccountId: '',
    amount: '',
    description: '',
  })
  const [loading, setLoading]   = useState(false)
  const [success, setSuccess]   = useState(null)  // transfer result object
  const [error, setError]       = useState('')

  const handleChange = e => {
    setForm(p => ({ ...p, [e.target.name]: e.target.value }))
    setError('')
    setSuccess(null)
  }

  const handleSubmit = async e => {
    e.preventDefault()
    if (form.fromAccountId === form.toAccountId) {
      setError('Source and destination accounts must be different')
      return
    }
    setLoading(true)
    setError('')
    try {
      const { data } = await transactionApi.transfer({
        fromAccountId: parseInt(form.fromAccountId),
        toAccountId:   parseInt(form.toAccountId),
        amount:        parseFloat(form.amount),
        description:   form.description || 'Fund transfer',
      })
      setSuccess(data)
      setForm({ fromAccountId: '', toAccountId: '', amount: '', description: '' })
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data || 'Transfer failed. Check account IDs and balance.')
    } finally {
      setLoading(false)
    }
  }

  const formatINR = v =>
    new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(v)

  return (
    <div className="page-wrapper" id="transfer-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Fund Transfer</h1>
          <p className="page-subtitle">Transfer money securely between accounts</p>
        </div>
      </div>

      <div style={{ maxWidth: 560, margin: '0 auto' }}>
        {/* Success Receipt */}
        {success && (
          <div
            className="glass-card gradient-border mb-6"
            style={{ animation: 'fadeInUp 0.4s ease', borderColor: 'var(--color-success)' }}
            id="transfer-success-receipt"
          >
            <div style={{ textAlign: 'center', marginBottom: 'var(--space-6)' }}>
              <div style={{ fontSize: '3rem', marginBottom: 'var(--space-3)' }}>✅</div>
              <h2 style={{ color: 'var(--color-success)', marginBottom: 'var(--space-2)' }}>
                Transfer Successful!
              </h2>
              <p style={{ color: 'var(--text-secondary)' }}>Your funds have been transferred securely.</p>
            </div>
            <div style={{ display: 'grid', gap: 'var(--space-3)', background: 'var(--color-surface-2)', borderRadius: 'var(--radius-md)', padding: 'var(--space-5)' }}>
              {[
                { label: 'Reference No.',  value: success.referenceNumber },
                { label: 'Amount',         value: formatINR(success.amount) },
                { label: 'Status',         value: success.status },
                { label: 'Message',        value: success.message },
              ].map(({ label, value }) => (
                <div key={label} style={{ display: 'flex', justifyContent: 'space-between' }}>
                  <span style={{ color: 'var(--text-secondary)', fontSize: '0.875rem' }}>{label}</span>
                  <span style={{ fontWeight: 600, fontFamily: label === 'Reference No.' ? 'monospace' : 'inherit' }}>
                    {value}
                  </span>
                </div>
              ))}
            </div>
            <button
              className="btn btn-secondary btn-full"
              style={{ marginTop: 'var(--space-4)' }}
              onClick={() => setSuccess(null)}
            >
              Make Another Transfer
            </button>
          </div>
        )}

        {/* Transfer Form */}
        {!success && (
          <div className="glass-card gradient-border">
            <h3 className="section-title mb-6">Transfer Details</h3>

            {error && <div className="alert alert-error mb-4">⚠️ {error}</div>}

            <form onSubmit={handleSubmit} id="transfer-form" noValidate>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 'var(--space-4)' }}>
                <div className="form-group">
                  <label className="form-label" htmlFor="fromAccountId">From Account ID</label>
                  <input
                    id="fromAccountId"
                    name="fromAccountId"
                    type="number"
                    className="form-input"
                    placeholder="Source account ID"
                    value={form.fromAccountId}
                    onChange={handleChange}
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="form-label" htmlFor="toAccountId">To Account ID</label>
                  <input
                    id="toAccountId"
                    name="toAccountId"
                    type="number"
                    className="form-input"
                    placeholder="Destination account ID"
                    value={form.toAccountId}
                    onChange={handleChange}
                    required
                  />
                </div>
              </div>

              <div className="form-group">
                <label className="form-label" htmlFor="transfer-amount">Amount (₹)</label>
                <input
                  id="transfer-amount"
                  name="amount"
                  type="number"
                  min="1"
                  step="0.01"
                  className="form-input"
                  placeholder="Enter amount to transfer"
                  value={form.amount}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="form-group">
                <label className="form-label" htmlFor="transfer-desc">Description (optional)</label>
                <input
                  id="transfer-desc"
                  name="description"
                  type="text"
                  className="form-input"
                  placeholder="e.g. Rent payment, Personal transfer"
                  value={form.description}
                  onChange={handleChange}
                />
              </div>

              {/* Preview */}
              {form.fromAccountId && form.toAccountId && form.amount && (
                <div style={{
                  background: 'rgba(59,130,246,0.06)',
                  border: '1px solid rgba(59,130,246,0.2)',
                  borderRadius: 'var(--radius-md)',
                  padding: 'var(--space-4)',
                  marginBottom: 'var(--space-4)',
                  fontSize: '0.875rem',
                  color: 'var(--text-secondary)',
                }}>
                  Transferring <strong style={{ color: 'var(--text-primary)' }}>
                    {formatINR(form.amount)}
                  </strong> from Account <strong style={{ color: 'var(--color-primary)' }}>
                    #{form.fromAccountId}
                  </strong> → Account <strong style={{ color: 'var(--color-accent)' }}>
                    #{form.toAccountId}
                  </strong>
                </div>
              )}

              <button
                id="transfer-submit-btn"
                type="submit"
                className="btn btn-primary btn-full btn-lg"
                disabled={loading}
              >
                {loading
                  ? <><span className="spinner spinner-sm" /> Processing…</>
                  : '🔄 Transfer Funds'
                }
              </button>
            </form>

            <div className="divider" style={{ margin: 'var(--space-5) 0' }} />

            <div style={{ fontSize: '0.8125rem', color: 'var(--text-muted)', display: 'flex', flexDirection: 'column', gap: 'var(--space-2)' }}>
              <div>🔒 Transfers are end-to-end secured with JWT authentication</div>
              <div>📋 All transactions are automatically audit-logged</div>
              <div>⚡ Inter-service communication via Spring WebClient</div>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
