import React from 'react'

const TYPE_CONFIG = {
  DEPOSIT:      { icon: '⬇️', cls: 'credit',   label: 'Deposit' },
  WITHDRAWAL:   { icon: '⬆️', cls: 'debit',    label: 'Withdrawal' },
  TRANSFER_IN:  { icon: '📥', cls: 'credit',   label: 'Transfer In' },
  TRANSFER_OUT: { icon: '📤', cls: 'debit',    label: 'Transfer Out' },
  DEFAULT:      { icon: '💱', cls: 'transfer', label: 'Transaction' },
}

/**
 * TransactionRow — renders a single transaction entry.
 */
export default function TransactionRow({ transaction }) {
  const config = TYPE_CONFIG[transaction.transactionType] || TYPE_CONFIG.DEFAULT
  const isCredit = config.cls === 'credit'
  const amount = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' })
    .format(transaction.amount)

  const date = transaction.transactionDate
    ? new Date(transaction.transactionDate).toLocaleDateString('en-IN', {
        day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit',
      })
    : '—'

  return (
    <div className="transaction-row" id={`txn-row-${transaction.id}`}>
      <div className={`txn-icon ${config.cls}`}>{config.icon}</div>

      <div className="txn-meta">
        <div className="txn-type">{config.label}</div>
        <div className="txn-desc">{transaction.description || 'No description'}</div>
        <div className="txn-date">{date}</div>
        {transaction.referenceNumber && (
          <div className="txn-ref">{transaction.referenceNumber}</div>
        )}
      </div>

      <div className={`txn-amount ${config.cls}`}>
        {isCredit ? '+' : '-'}{amount}
      </div>
    </div>
  )
}
