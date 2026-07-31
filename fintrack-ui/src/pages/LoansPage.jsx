import React, { useState, useEffect } from 'react'
import { loanApi } from '../services/api'
import LoanSummary from '../components/LoanSummary'

const LOAN_TYPES = ['HOME', 'PERSONAL', 'VEHICLE', 'EDUCATION']

/**
 * LoansPage — apply for loans, view existing loans, and use EMI calculator.
 */
export default function LoansPage() {
  const [loans, setLoans]     = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError]     = useState('')
  const [success, setSuccess] = useState('')
  const [showForm, setShowForm] = useState(false)

  // EMI Calculator
  const [emiForm, setEmiForm]   = useState({ amount: '', rate: '', tenure: '' })
  const [emiResult, setEmiResult] = useState(null)
  const [emiLoading, setEmiLoading] = useState(false)

  // Loan application
  const [loanForm, setLoanForm] = useState({
    customerId: '', loanAmount: '', interestRate: '', tenureMonths: '', loanType: 'HOME'
  })

  const load = async () => {
    try {
      setLoading(true)
      const { data } = await loanApi.getAll()
      setLoans(data || [])
    } catch {
      setError('Failed to load loans')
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

  const handleApply = async e => {
    e.preventDefault()
    try {
      await loanApi.apply({
        customerId:   parseInt(loanForm.customerId),
        loanAmount:   parseFloat(loanForm.loanAmount),
        interestRate: parseFloat(loanForm.interestRate),
        tenureMonths: parseInt(loanForm.tenureMonths),
        loanType:     loanForm.loanType,
      })
      notify('Loan application approved! 🎉')
      setShowForm(false)
      setLoanForm({ customerId: '', loanAmount: '', interestRate: '', tenureMonths: '', loanType: 'HOME' })
      load()
    } catch (err) {
      notify(err.response?.data?.message || 'Loan application failed', true)
    }
  }

  const handleCalcEmi = async e => {
    e.preventDefault()
    if (!emiForm.amount || !emiForm.rate || !emiForm.tenure) return
    setEmiLoading(true)
    setEmiResult(null)
    try {
      const { data } = await loanApi.calculateEmi(
        parseFloat(emiForm.amount),
        parseFloat(emiForm.rate),
        parseInt(emiForm.tenure)
      )
      setEmiResult(data)
    } catch {
      notify('EMI calculation failed', true)
    } finally {
      setEmiLoading(false)
    }
  }

  const formatINR = v =>
    new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(v)

  if (loading) return <div className="page-wrapper"><div className="spinner-wrapper"><div className="spinner" /></div></div>

  return (
    <div className="page-wrapper" id="loans-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Loans</h1>
          <p className="page-subtitle">{loans.length} loan{loans.length !== 1 ? 's' : ''} found</p>
        </div>
        <button id="apply-loan-btn" className="btn btn-primary" onClick={() => setShowForm(p => !p)}>
          {showForm ? '✕ Cancel' : '+ Apply for Loan'}
        </button>
      </div>

      {error   && <div className="alert alert-error mb-6">⚠️ {error}</div>}
      {success && <div className="alert alert-success mb-6">✅ {success}</div>}

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 380px', gap: 'var(--space-8)', alignItems: 'start' }}>
        {/* Left: Loans List + Application Form */}
        <div>
          {/* Application Form */}
          {showForm && (
            <div className="glass-card mb-6" id="loan-application-form">
              <h3 className="section-title mb-4">New Loan Application</h3>
              <form onSubmit={handleApply}>
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 'var(--space-4)' }}>
                  <div className="form-group">
                    <label className="form-label" htmlFor="loan-cust-id">Customer ID</label>
                    <input id="loan-cust-id" type="number" className="form-input" placeholder="e.g. 1"
                      value={loanForm.customerId}
                      onChange={e => setLoanForm(p => ({ ...p, customerId: e.target.value }))} required />
                  </div>
                  <div className="form-group">
                    <label className="form-label" htmlFor="loan-type">Loan Type</label>
                    <select id="loan-type" className="form-input"
                      value={loanForm.loanType}
                      onChange={e => setLoanForm(p => ({ ...p, loanType: e.target.value }))}>
                      {LOAN_TYPES.map(t => <option key={t}>{t}</option>)}
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="form-label" htmlFor="loan-amount">Loan Amount (₹)</label>
                    <input id="loan-amount" type="number" min="1000" step="1000" className="form-input"
                      placeholder="e.g. 500000"
                      value={loanForm.loanAmount}
                      onChange={e => setLoanForm(p => ({ ...p, loanAmount: e.target.value }))} required />
                  </div>
                  <div className="form-group">
                    <label className="form-label" htmlFor="interest-rate">Interest Rate (% p.a.)</label>
                    <input id="interest-rate" type="number" min="0" max="36" step="0.1" className="form-input"
                      placeholder="e.g. 10.5"
                      value={loanForm.interestRate}
                      onChange={e => setLoanForm(p => ({ ...p, interestRate: e.target.value }))} required />
                  </div>
                  <div className="form-group">
                    <label className="form-label" htmlFor="tenure-months">Tenure (Months)</label>
                    <input id="tenure-months" type="number" min="1" max="360" className="form-input"
                      placeholder="e.g. 60"
                      value={loanForm.tenureMonths}
                      onChange={e => setLoanForm(p => ({ ...p, tenureMonths: e.target.value }))} required />
                  </div>
                </div>
                <button type="submit" className="btn btn-primary" id="loan-submit-btn">
                  📋 Submit Application
                </button>
              </form>
            </div>
          )}

          {/* Loans Grid */}
          <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-4)' }}>
            {loans.length === 0
              ? <div className="glass-card text-center text-secondary" style={{ padding: 'var(--space-10)' }}>
                  No loans found. Apply for your first loan!
                </div>
              : loans.map(loan => <LoanSummary key={loan.id} loan={loan} />)
            }
          </div>
        </div>

        {/* Right: EMI Calculator */}
        <div className="glass-card gradient-border" id="emi-calculator" style={{ position: 'sticky', top: 80 }}>
          <h3 className="section-title mb-4">🧮 EMI Calculator</h3>
          <p className="text-secondary mb-4" style={{ fontSize: '0.875rem' }}>
            Mirrors the PL/SQL <code style={{ color: 'var(--color-accent)', background: 'rgba(6,182,212,0.08)', padding: '2px 6px', borderRadius: 4 }}>CalculateMonthlyInstallment</code> function.
          </p>

          <form onSubmit={handleCalcEmi} id="emi-form">
            <div className="form-group">
              <label className="form-label" htmlFor="emi-amount">Principal Amount (₹)</label>
              <input id="emi-amount" type="number" min="1" step="1000" className="form-input"
                placeholder="e.g. 500000"
                value={emiForm.amount}
                onChange={e => setEmiForm(p => ({ ...p, amount: e.target.value }))} required />
            </div>
            <div className="form-group">
              <label className="form-label" htmlFor="emi-rate">Annual Interest Rate (%)</label>
              <input id="emi-rate" type="number" min="0" max="36" step="0.1" className="form-input"
                placeholder="e.g. 10.5"
                value={emiForm.rate}
                onChange={e => setEmiForm(p => ({ ...p, rate: e.target.value }))} required />
            </div>
            <div className="form-group">
              <label className="form-label" htmlFor="emi-tenure">Tenure (Months)</label>
              <input id="emi-tenure" type="number" min="1" max="360" className="form-input"
                placeholder="e.g. 60"
                value={emiForm.tenure}
                onChange={e => setEmiForm(p => ({ ...p, tenure: e.target.value }))} required />
            </div>
            <button id="calc-emi-btn" type="submit" className="btn btn-primary btn-full" disabled={emiLoading}>
              {emiLoading ? <><span className="spinner spinner-sm" /> Calculating…</> : '🔢 Calculate EMI'}
            </button>
          </form>

          {emiResult && (
            <div style={{ marginTop: 'var(--space-6)', animation: 'fadeInUp 0.3s ease' }} id="emi-result">
              <div className="divider" />
              {[
                { label: 'Monthly EMI',    value: formatINR(emiResult.monthlyInstallment), highlight: true },
                { label: 'Total Payment',  value: formatINR(emiResult.totalPayment) },
                { label: 'Total Interest', value: formatINR(emiResult.totalInterest), color: 'var(--color-warning)' },
                { label: 'Principal',      value: formatINR(emiResult.loanAmount) },
                { label: 'Rate',           value: `${emiResult.interestRate}% p.a.` },
                { label: 'Tenure',         value: `${emiResult.tenureMonths} months` },
              ].map(({ label, value, highlight, color }) => (
                <div key={label} style={{
                  display: 'flex', justifyContent: 'space-between',
                  padding: 'var(--space-2) 0',
                  borderBottom: '1px solid var(--color-border)',
                }}>
                  <span style={{ fontSize: '0.875rem', color: 'var(--text-secondary)' }}>{label}</span>
                  <span style={{
                    fontWeight: highlight ? 800 : 600,
                    fontSize: highlight ? '1.1rem' : '0.9rem',
                    color: color || (highlight ? 'var(--color-primary)' : 'var(--text-primary)'),
                  }}>{value}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
