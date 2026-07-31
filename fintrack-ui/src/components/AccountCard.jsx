import React from 'react'

const ACCOUNT_ICONS = { SAVINGS: '🏦', CURRENT: '💳', DEFAULT: '💰' }

/**
 * AccountCard — displays an account summary with balance and status.
 */
export default function AccountCard({ account, onClick }) {
  const icon = ACCOUNT_ICONS[account.accountType] || ACCOUNT_ICONS.DEFAULT
  const balance = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' })
    .format(account.balance)

  return (
    <div
      className="account-card"
      onClick={() => onClick?.(account)}
      id={`account-card-${account.id}`}
      role="button"
      tabIndex={0}
      onKeyDown={e => e.key === 'Enter' && onClick?.(account)}
    >
      <div className="account-card-left">
        <div
          className="account-card-icon"
          style={{
            background: account.accountType === 'SAVINGS'
              ? 'rgba(59,130,246,0.12)'
              : 'rgba(139,92,246,0.12)',
          }}
        >
          {icon}
        </div>
        <div>
          <div className="account-card-name">
            {account.accountType} Account
          </div>
          <div className="account-card-number">{account.accountNumber}</div>
          <div className="account-card-type">Customer #{account.customerId}</div>
        </div>
      </div>

      <div style={{ textAlign: 'right' }}>
        <div
          className="account-card-balance"
          style={{
            color: account.balance > 0 ? 'var(--color-success)' : 'var(--text-secondary)',
          }}
        >
          {balance}
        </div>
        <span className={`account-card-status ${account.status}`}>
          {account.status}
        </span>
      </div>
    </div>
  )
}
