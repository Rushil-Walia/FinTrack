import React, { useState, useEffect } from 'react'
import { transactionApi } from '../services/api'
import TransactionRow from '../components/TransactionRow'

/**
 * TransactionsPage — full transaction history with account filter and monthly statement.
 */
export default function TransactionsPage() {
  const [transactions, setTransactions] = useState([])
  const [loading, setLoading]           = useState(true)
  const [error, setError]               = useState('')
  const [accountFilter, setAccountFilter] = useState('')
  const [year, setYear]   = useState(new Date().getFullYear())
  const [month, setMonth] = useState(new Date().getMonth() + 1)
  const [stmtMode, setStmtMode] = useState(false)
  const [stmtResult, setStmtResult] = useState([])

  const load = async () => {
    try {
      setLoading(true)
      const { data } = await transactionApi.getAll()
      setTransactions(data || [])
    } catch {
      setError('Failed to load transactions')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const filterByAccount = async () => {
    if (!accountFilter) { load(); return }
    try {
      setLoading(true)
      const { data } = await transactionApi.getByAccountId(accountFilter)
      setTransactions(data || [])
    } catch {
      setError('No transactions found for that account')
    } finally {
      setLoading(false)
    }
  }

  const loadStatement = async () => {
    if (!accountFilter) { setError('Enter an Account ID for monthly statement'); return }
    try {
      setLoading(true)
      const { data } = await transactionApi.getMonthlyStatement(accountFilter, year, month)
      setStmtResult(data || [])
      setStmtMode(true)
    } catch {
      setError('Failed to load statement')
    } finally {
      setLoading(false)
    }
  }

  const displayed = stmtMode ? stmtResult : transactions
  const MONTHS = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec']

  if (loading) return <div className="page-wrapper"><div className="spinner-wrapper"><div className="spinner" /></div></div>

  return (
    <div className="page-wrapper" id="transactions-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Transactions</h1>
          <p className="page-subtitle">
            {stmtMode
              ? `Monthly statement — ${MONTHS[month - 1]} ${year} (${displayed.length} records)`
              : `${displayed.length} transaction${displayed.length !== 1 ? 's' : ''}`}
          </p>
        </div>
        {stmtMode && (
          <button className="btn btn-secondary" onClick={() => { setStmtMode(false); load() }}>
            ← All Transactions
          </button>
        )}
      </div>

      {error && <div className="alert alert-error mb-6">⚠️ {error}</div>}

      {/* Filter Bar */}
      <div className="glass-card mb-6">
        <div style={{ display: 'flex', gap: 'var(--space-4)', flexWrap: 'wrap', alignItems: 'flex-end' }}>
          <div className="form-group" style={{ marginBottom: 0, minWidth: 160 }}>
            <label className="form-label" htmlFor="account-id-filter">Account ID</label>
            <input
              id="account-id-filter"
              type="number"
              className="form-input"
              placeholder="e.g. 1"
              value={accountFilter}
              onChange={e => { setAccountFilter(e.target.value); setStmtMode(false) }}
            />
          </div>
          <button id="filter-account-btn" className="btn btn-secondary" onClick={filterByAccount}>
            🔍 Filter
          </button>

          <div className="divider-text" style={{ margin: '0 var(--space-2)' }}>|</div>

          {/* Monthly Statement */}
          <div className="form-group" style={{ marginBottom: 0, minWidth: 90 }}>
            <label className="form-label" htmlFor="stmt-month">Month</label>
            <select id="stmt-month" className="form-input"
              value={month} onChange={e => setMonth(Number(e.target.value))}>
              {MONTHS.map((m, i) => <option key={m} value={i + 1}>{m}</option>)}
            </select>
          </div>
          <div className="form-group" style={{ marginBottom: 0, minWidth: 100 }}>
            <label className="form-label" htmlFor="stmt-year">Year</label>
            <input id="stmt-year" type="number" className="form-input"
              value={year} onChange={e => setYear(Number(e.target.value))} min="2020" max="2030" />
          </div>
          <button id="get-statement-btn" className="btn btn-primary" onClick={loadStatement}>
            📄 Statement
          </button>

          <button id="reset-filter-btn" className="btn btn-ghost btn-sm" onClick={() => { setAccountFilter(''); setStmtMode(false); load() }}>
            ↩ Reset
          </button>
        </div>
      </div>

      {/* Summary Stats */}
      {displayed.length > 0 && (() => {
        const credits = displayed.filter(t => ['DEPOSIT','TRANSFER_IN'].includes(t.transactionType)).reduce((s,t) => s+t.amount, 0)
        const debits  = displayed.filter(t => ['WITHDRAWAL','TRANSFER_OUT'].includes(t.transactionType)).reduce((s,t) => s+t.amount, 0)
        return (
          <div className="stat-cards-grid mb-6" style={{ gridTemplateColumns: 'repeat(3, 1fr)' }}>
            <div className="stat-card green">
              <div className="stat-card-label">Total Credits</div>
              <div className="stat-card-value" style={{ fontSize: '1.4rem' }}>₹{credits.toLocaleString('en-IN')}</div>
            </div>
            <div className="stat-card" style={{ '--stat-bg': 'red' }}>
              <div className="stat-card-label" style={{ color: 'var(--color-danger)' }}>Total Debits</div>
              <div className="stat-card-value" style={{ fontSize: '1.4rem', color: 'var(--color-danger)' }}>₹{debits.toLocaleString('en-IN')}</div>
            </div>
            <div className="stat-card blue">
              <div className="stat-card-label">Net Flow</div>
              <div className="stat-card-value" style={{ fontSize: '1.4rem', color: credits - debits >= 0 ? 'var(--color-success)' : 'var(--color-danger)' }}>
                {credits - debits >= 0 ? '+' : ''}₹{(credits - debits).toLocaleString('en-IN')}
              </div>
            </div>
          </div>
        )
      })()}

      {/* Transaction List */}
      <div className="table-wrapper">
        {displayed.length === 0
          ? <div style={{ padding: 'var(--space-10)', textAlign: 'center', color: 'var(--text-secondary)' }}>
              No transactions found
            </div>
          : [...displayed]
              .sort((a, b) => new Date(b.transactionDate) - new Date(a.transactionDate))
              .map(t => <TransactionRow key={t.id} transaction={t} />)
        }
      </div>
    </div>
  )
}
