import React, { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { accountApi } from '../services/api'
import { transactionApi } from '../services/api'
import { loanApi } from '../services/api'
import { useAuth } from '../context/AuthContext'
import StatCard from '../components/StatCard'
import AccountCard from '../components/AccountCard'
import TransactionRow from '../components/TransactionRow'

/**
 * DashboardPage — overview of accounts, latest transactions, and loan summary.
 * Uses parallel API calls for performance.
 */
export default function DashboardPage() {
  const { user } = useAuth()
  const navigate = useNavigate()

  const [accounts, setAccounts]         = useState([])
  const [transactions, setTransactions] = useState([])
  const [loans, setLoans]               = useState([])
  const [loading, setLoading]           = useState(true)
  const [error, setError]               = useState('')

  useEffect(() => {
    const load = async () => {
      try {
        const [accRes, txnRes, loanRes] = await Promise.allSettled([
          accountApi.getAll(),
          transactionApi.getAll(),
          loanApi.getAll(),
        ])
        if (accRes.status  === 'fulfilled') setAccounts(accRes.value.data  || [])
        if (txnRes.status  === 'fulfilled') setTransactions(txnRes.value.data || [])
        if (loanRes.status === 'fulfilled') setLoans(loanRes.value.data    || [])
      } catch {
        setError('Failed to load dashboard data')
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [])

  const totalBalance = accounts.reduce((s, a) => s + (a.balance || 0), 0)
  const activeAccounts = accounts.filter(a => a.status === 'ACTIVE').length
  const activeLoans = loans.filter(l => l.status === 'ACTIVE').length
  const totalEmi = loans
    .filter(l => l.status === 'ACTIVE')
    .reduce((s, l) => s + (l.monthlyInstallment || 0), 0)

  const formatINR = v =>
    new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(v)

  const recentTxns = [...transactions]
    .sort((a, b) => new Date(b.transactionDate) - new Date(a.transactionDate))
    .slice(0, 5)

  if (loading) {
    return (
      <div className="page-wrapper">
        <div className="spinner-wrapper"><div className="spinner" /></div>
      </div>
    )
  }

  return (
    <div className="page-wrapper" id="dashboard-page">
      {/* Greeting */}
      <div className="page-header">
        <div>
          <h1 className="page-title">
            Good {new Date().getHours() < 12 ? 'Morning' : new Date().getHours() < 18 ? 'Afternoon' : 'Evening'},&nbsp;
            <span className="text-gradient">{user?.fullName?.split(' ')[0] || user?.username}</span> 👋
          </h1>
          <p className="page-subtitle">
            {new Date().toLocaleDateString('en-IN', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })}
          </p>
        </div>
        <button className="btn btn-primary" onClick={() => navigate('/transfer')} id="quick-transfer-btn">
          🔄 Quick Transfer
        </button>
      </div>

      {error && <div className="alert alert-error mb-6">⚠️ {error}</div>}

      {/* KPI Cards */}
      <div className="stat-cards-grid">
        <StatCard icon="💰" label="Total Balance"    value={formatINR(totalBalance)} color="blue"   change="All accounts combined" changeType="positive" />
        <StatCard icon="🏦" label="Active Accounts"  value={activeAccounts}          color="cyan"   change={`of ${accounts.length} total`} changeType="positive" />
        <StatCard icon="📋" label="Active Loans"     value={activeLoans}             color="purple" change={`of ${loans.length} total`} changeType={activeLoans > 0 ? 'negative' : 'positive'} />
        <StatCard icon="📅" label="Monthly EMI Due"  value={formatINR(totalEmi)}     color="green"  change="Total across all loans" changeType={totalEmi > 0 ? 'negative' : 'positive'} />
      </div>

      {/* Dashboard Grid */}
      <div className="dashboard-grid">
        {/* Accounts */}
        <div className="section">
          <div className="section-header">
            <h3 className="section-title">My Accounts</h3>
            <button className="btn btn-secondary btn-sm" onClick={() => navigate('/accounts')}>
              View All →
            </button>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
            {accounts.length === 0
              ? <div className="glass-card text-center text-secondary">No accounts found. <button className="btn btn-ghost btn-sm" onClick={() => navigate('/accounts')}>Open one →</button></div>
              : accounts.slice(0, 3).map(a => (
                  <AccountCard key={a.id} account={a} onClick={() => navigate('/accounts')} />
                ))
            }
          </div>
        </div>

        {/* Recent Transactions */}
        <div className="section">
          <div className="section-header">
            <h3 className="section-title">Recent Transactions</h3>
            <button className="btn btn-secondary btn-sm" onClick={() => navigate('/transactions')}>
              View All →
            </button>
          </div>
          <div className="table-wrapper">
            {recentTxns.length === 0
              ? <div style={{ padding: 'var(--space-8)', textAlign: 'center', color: 'var(--text-secondary)' }}>No transactions yet</div>
              : recentTxns.map(t => <TransactionRow key={t.id} transaction={t} />)
            }
          </div>
        </div>
      </div>

      {/* Quick Actions */}
      <div className="section">
        <h3 className="section-title mb-4">Quick Actions</h3>
        <div style={{ display: 'flex', gap: 'var(--space-4)', flexWrap: 'wrap' }}>
          {[
            { icon: '🏦', label: 'Open Account',  action: () => navigate('/accounts') },
            { icon: '🔄', label: 'Transfer Funds', action: () => navigate('/transfer') },
            { icon: '📋', label: 'Apply for Loan', action: () => navigate('/loans') },
            { icon: '📄', label: 'View Statement', action: () => navigate('/transactions') },
          ].map(({ icon, label, action }) => (
            <button
              key={label}
              className="btn btn-secondary"
              onClick={action}
              id={`quick-action-${label.toLowerCase().replace(/\s+/g, '-')}`}
            >
              {icon} {label}
            </button>
          ))}
        </div>
      </div>
    </div>
  )
}
