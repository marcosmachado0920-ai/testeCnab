import React from 'react'
import { TransactionList } from './TransactionList'

const styles = {
  section: {
    background: 'var(--color-white)',
    borderRadius: 'var(--radius-lg)',
    boxShadow: 'var(--shadow-md)',
    padding: '2rem',
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '1.5rem',
    flexWrap: 'wrap',
    gap: '1rem',
  },
  titleBlock: {},
  title: {
    fontSize: '1.25rem',
    fontWeight: 700,
    color: 'var(--color-gray-900)',
    marginBottom: '0.25rem',
  },
  subtitle: {
    fontSize: '0.875rem',
    color: 'var(--color-gray-500)',
  },
  refreshBtn: {
    padding: '0.5rem 1rem',
    background: 'var(--color-primary)',
    color: 'var(--color-white)',
    border: 'none',
    borderRadius: 'var(--radius)',
    fontSize: '0.875rem',
    fontWeight: 600,
    cursor: 'pointer',
    transition: 'background 0.2s',
  },
  empty: {
    textAlign: 'center',
    padding: '3rem',
    color: 'var(--color-gray-500)',
  },
  emptyIcon: {
    fontSize: '3rem',
    display: 'block',
    marginBottom: '0.75rem',
  },
  storeCard: {
    border: '1px solid var(--color-gray-200)',
    borderRadius: 'var(--radius)',
    marginBottom: '1rem',
    overflow: 'hidden',
  },
  storeHeader: (isExpanded) => ({
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: '1rem 1.25rem',
    background: isExpanded ? 'var(--color-primary-light)' : 'var(--color-gray-50)',
    cursor: 'pointer',
    transition: 'background 0.2s',
    flexWrap: 'wrap',
    gap: '0.5rem',
  }),
  storeInfo: {
    display: 'flex',
    flexDirection: 'column',
    gap: '0.2rem',
  },
  storeName: {
    fontWeight: 700,
    fontSize: '1rem',
    color: 'var(--color-gray-900)',
  },
  storeOwner: {
    fontSize: '0.8rem',
    color: 'var(--color-gray-500)',
  },
  storeRight: {
    display: 'flex',
    alignItems: 'center',
    gap: '1rem',
  },
  balanceBlock: {
    textAlign: 'right',
  },
  balanceLabel: {
    fontSize: '0.7rem',
    color: 'var(--color-gray-500)',
    textTransform: 'uppercase',
    letterSpacing: '0.05em',
    display: 'block',
  },
  balanceValue: (isPositive) => ({
    fontWeight: 700,
    fontSize: '1rem',
    color: isPositive ? 'var(--color-success)' : 'var(--color-danger)',
  }),
  txCount: {
    fontSize: '0.75rem',
    color: 'var(--color-gray-500)',
  },
  chevron: (isExpanded) => ({
    fontSize: '0.75rem',
    color: 'var(--color-gray-500)',
    transform: isExpanded ? 'rotate(180deg)' : 'rotate(0deg)',
    transition: 'transform 0.2s',
    display: 'inline-block',
  }),
  transactionsBody: {
    padding: '1rem 1.25rem',
    borderTop: '1px solid var(--color-gray-200)',
  },
  summaryBar: {
    display: 'flex',
    gap: '1.5rem',
    marginBottom: '0.75rem',
    flexWrap: 'wrap',
  },
  summaryItem: {
    fontSize: '0.8rem',
    color: 'var(--color-gray-600)',
  },
  loading: {
    textAlign: 'center',
    padding: '2rem',
    color: 'var(--color-gray-500)',
    fontSize: '0.95rem',
  },
}

function formatCurrency(value) {
  return new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  }).format(value)
}

function StoreCard({ store, isExpanded, onToggle }) {
  const isPositive = parseFloat(store.balance) >= 0

  const incoming = store.transactions
    .filter(t => t.sign === '+')
    .reduce((acc, t) => acc + parseFloat(t.amount), 0)

  const outgoing = store.transactions
    .filter(t => t.sign === '-')
    .reduce((acc, t) => acc + parseFloat(t.amount), 0)

  return (
    <div style={styles.storeCard}>
      <div
        style={styles.storeHeader(isExpanded)}
        onClick={onToggle}
        role="button"
        aria-expanded={isExpanded}
        aria-label={`Expandir detalhes da loja ${store.storeName}`}
        tabIndex={0}
        onKeyDown={(e) => e.key === 'Enter' && onToggle()}
      >
        <div style={styles.storeInfo}>
          <span style={styles.storeName}>🏪 {store.storeName}</span>
          <span style={styles.storeOwner}>👤 {store.storeOwner}</span>
        </div>
        <div style={styles.storeRight}>
          <div style={styles.balanceBlock}>
            <span style={styles.balanceLabel}>Saldo</span>
            <span style={styles.balanceValue(isPositive)}>
              {isPositive ? '+' : ''}{formatCurrency(store.balance)}
            </span>
          </div>
          <span style={styles.txCount}>{store.transactions.length} transações</span>
          <span style={styles.chevron(isExpanded)}>▼</span>
        </div>
      </div>

      {isExpanded && (
        <div style={styles.transactionsBody}>
          <div style={styles.summaryBar}>
            <span style={styles.summaryItem}>
              📈 Entradas: <strong style={{ color: 'var(--color-success)' }}>{formatCurrency(incoming)}</strong>
            </span>
            <span style={styles.summaryItem}>
              📉 Saídas: <strong style={{ color: 'var(--color-danger)' }}>{formatCurrency(outgoing)}</strong>
            </span>
            <span style={styles.summaryItem}>
              💰 Saldo: <strong style={{ color: isPositive ? 'var(--color-success)' : 'var(--color-danger)' }}>
                {isPositive ? '+' : ''}{formatCurrency(store.balance)}
              </strong>
            </span>
          </div>
          <TransactionList transactions={store.transactions} />
        </div>
      )}
    </div>
  )
}

export function StoreList({ storeReport, isLoading, onRefresh, expandedStore, onToggleStore }) {
  return (
    <section style={styles.section} aria-label="Relatório de lojas">
      <div style={styles.header}>
        <div style={styles.titleBlock}>
          <h2 style={styles.title}>📊 Operações por Loja</h2>
          <p style={styles.subtitle}>
            {storeReport.length > 0
              ? `${storeReport.length} loja(s) encontrada(s)`
              : 'Nenhuma loja cadastrada ainda'}
          </p>
        </div>
        <button
          style={styles.refreshBtn}
          onClick={onRefresh}
          disabled={isLoading}
          aria-label="Atualizar lista de lojas"
        >
          {isLoading ? '⏳ Atualizando...' : '🔄 Atualizar'}
        </button>
      </div>

      {isLoading && (
        <div style={styles.loading} aria-live="polite">
          ⏳ Carregando dados...
        </div>
      )}

      {!isLoading && storeReport.length === 0 && (
        <div style={styles.empty} aria-live="polite">
          <span style={styles.emptyIcon}>📭</span>
          <p>Nenhuma movimentação importada ainda.</p>
          <p style={{ fontSize: '0.85rem', marginTop: '0.5rem' }}>
            Faça o upload de um arquivo CNAB para começar.
          </p>
        </div>
      )}

      {!isLoading && storeReport.map((store) => (
        <StoreCard
          key={store.storeName}
          store={store}
          isExpanded={expandedStore === store.storeName}
          onToggle={() => onToggleStore(store.storeName)}
        />
      ))}
    </section>
  )
}
