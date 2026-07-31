import React from 'react'

const LOAN_ICONS = { HOME: '🏠', PERSONAL: '👤', VEHICLE: '🚗', EDUCATION: '🎓', DEFAULT: '📋' }

/**
 * LoanSummary — displays loan details with repayment progress bar.
 */
export default function LoanSummary({ loan }) {
  const icon = LOAN_ICONS[loan.loanType] || LOAN_ICONS.DEFAULT

  const formatINR = v =>
    new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(v)

  // Progress = elapsed months / total months
  const startDate = loan.startDate ? new Date(loan.startDate) : null
  const endDate   = loan.endDate   ? new Date(loan.endDate)   : null
  let progress = 0
  if (startDate && endDate) {
    const now = new Date()
    const total = endDate - startDate
    const elapsed = Math.min(now - startDate, total)
    progress = Math.max(0, Math.min(100, (elapsed / total) * 100))
  }

  const formatDate = d => d ? new Date(d).toLocaleDateString('en-IN', { month: 'short', year: 'numeric' }) : '—'

  return (
    <div className="loan-card" id={`loan-card-${loan.id}`}>
      <div className="loan-card-header">
        <span className="loan-type-badge">{icon} {loan.loanType} Loan</span>
        <span className={`loan-status-badge ${loan.status}`}>{loan.status}</span>
      </div>

      <div style={{ marginBottom: 'var(--space-3)' }}>
        <div style={{ fontSize: '1.625rem', fontWeight: 800, marginBottom: 2 }}>
          {formatINR(loan.loanAmount)}
        </div>
        <div style={{ fontSize: '0.8125rem', color: 'var(--text-secondary)' }}>
          Loan Amount • {loan.interestRate}% p.a. • {loan.tenureMonths} months
        </div>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 'var(--space-4)', marginBottom: 'var(--space-4)' }}>
        <div>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginBottom: 2 }}>Monthly EMI</div>
          <div style={{ fontSize: '1.1rem', fontWeight: 700, color: 'var(--color-primary)' }}>
            {formatINR(loan.monthlyInstallment)}
          </div>
        </div>
        <div>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginBottom: 2 }}>Duration</div>
          <div style={{ fontSize: '0.9rem', fontWeight: 600 }}>
            {formatDate(loan.startDate)} → {formatDate(loan.endDate)}
          </div>
        </div>
      </div>

      {/* Repayment Progress */}
      <div>
        <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 'var(--space-2)', fontSize: '0.8rem' }}>
          <span style={{ color: 'var(--text-secondary)' }}>Repayment Progress</span>
          <span style={{ color: 'var(--color-primary)', fontWeight: 600 }}>{Math.round(progress)}%</span>
        </div>
        <div className="loan-progress-bar">
          <div className="loan-progress-fill" style={{ width: `${progress}%` }} />
        </div>
      </div>
    </div>
  )
}
