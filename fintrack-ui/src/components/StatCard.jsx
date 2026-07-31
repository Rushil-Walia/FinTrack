import React from 'react'

/**
 * StatCard — KPI card for the dashboard.
 * Supports color variants: blue, purple, cyan, green.
 */
export default function StatCard({ icon, label, value, change, changeType = 'positive', color = 'blue' }) {
  return (
    <div className={`stat-card ${color}`} id={`stat-card-${label.toLowerCase().replace(/\s+/g, '-')}`}>
      <div className="stat-card-icon">{icon}</div>
      <div className="stat-card-label">{label}</div>
      <div className="stat-card-value">{value}</div>
      {change && (
        <div className={`stat-card-change ${changeType}`}>
          {changeType === 'positive' ? '↑' : '↓'} {change}
        </div>
      )}
    </div>
  )
}
