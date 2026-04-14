import React from 'react'

const NATURE_COLORS = {
  'Entrada': { bg: 'var(--color-success-light)', color: 'var(--color-success)' },
  'Saída': { bg: 'var(--color-danger-light)', color: 'var(--color-danger)' },
}

const styles = {
  table: {
    width: '100%',
    borderCollapse: 'collapse',
    fontSize: '0.85rem',
  },
  thead: {
    background: 'var(--color-gray-100)',
  },
  th: {
    padding: '0.6rem 0.75rem',
    textAlign: 'left',
    fontWeight: 600,
    color: 'var(--color-gray-700)',
    borderBottom: '1px solid var(--color-gray-200)',
    whiteSpace: 'nowrap',
  },
  td: {
    padding: '0.6rem 0.75rem',
    borderBottom: '1px solid var(--color-gray-100)',
    color: 'var(--color-gray-700)',
  },
  badge: (nature) => ({
    display: 'inline-block',
    padding: '0.2rem 0.5rem',
    borderRadius: '99px',
    fontSize: '0.75rem',
    fontWeight: 600,
    background: NATURE_COLORS[nature]?.bg || 'var(--color-gray-100)',
    color: NATURE_COLORS[nature]?.color || 'var(--color-gray-700)',
  }),
  amount: (sign) => ({
    fontWeight: 600,
    color: sign === '+' ? 'var(--color-success)' : 'var(--color-danger)',
  }),
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  const [year, month, day] = dateStr.split('-')
  return `${day}/${month}/${year}`
}

function formatTime(timeStr) {
  if (!timeStr) return '-'
  return timeStr.substring(0, 5)
}

function formatCurrency(value) {
  return new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  }).format(value)
}

export function TransactionList({ transactions }) {
  if (!transactions || transactions.length === 0) {
    return (
      <p style={{ color: 'var(--color-gray-500)', fontSize: '0.875rem', padding: '0.5rem 0' }}>
        Nenhuma transação encontrada.
      </p>
    )
  }

  return (
    <div style={{ overflowX: 'auto' }}>
      <table style={styles.table} aria-label="Lista de transações">
        <thead style={styles.thead}>
          <tr>
            <th style={styles.th}>Tipo</th>
            <th style={styles.th}>Descrição</th>
            <th style={styles.th}>Natureza</th>
            <th style={styles.th}>Data</th>
            <th style={styles.th}>Hora</th>
            <th style={styles.th}>Valor</th>
            <th style={styles.th}>CPF</th>
            <th style={styles.th}>Cartão</th>
          </tr>
        </thead>
        <tbody>
          {transactions.map((tx) => (
            <tr key={tx.id} style={{ transition: 'background 0.1s' }}
                onMouseEnter={e => e.currentTarget.style.background = 'var(--color-gray-50)'}
                onMouseLeave={e => e.currentTarget.style.background = ''}>
              <td style={styles.td}>
                <span style={{ fontWeight: 600, color: 'var(--color-gray-700)' }}>
                  {tx.type}
                </span>
              </td>
              <td style={styles.td}>{tx.description}</td>
              <td style={styles.td}>
                <span style={styles.badge(tx.nature)}>{tx.nature}</span>
              </td>
              <td style={styles.td}>{formatDate(tx.occurrenceDate)}</td>
              <td style={styles.td}>{formatTime(tx.occurrenceTime)}</td>
              <td style={{ ...styles.td, ...styles.amount(tx.sign) }}>
                {tx.sign === '+' ? '+' : ''}{formatCurrency(tx.amount)}
              </td>
              <td style={styles.td}>{tx.cpf}</td>
              <td style={styles.td}>{tx.card}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
