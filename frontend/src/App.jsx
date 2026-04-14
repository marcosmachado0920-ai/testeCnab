import React, { useEffect } from 'react'
import { FileUpload } from './components/FileUpload'
import { StoreList } from './components/StoreList'
import { useCnab } from './hooks/useCnab'

const styles = {
  app: {
    minHeight: '100vh',
    display: 'flex',
    flexDirection: 'column',
  },
  header: {
    background: 'var(--color-primary)',
    color: 'var(--color-white)',
    padding: '1.25rem 2rem',
    boxShadow: 'var(--shadow-md)',
  },
  headerInner: {
    maxWidth: '1200px',
    margin: '0 auto',
    display: 'flex',
    alignItems: 'center',
    gap: '0.75rem',
  },
  logo: {
    fontSize: '1.75rem',
  },
  headerText: {},
  headerTitle: {
    fontSize: '1.3rem',
    fontWeight: 700,
    letterSpacing: '-0.02em',
  },
  headerSubtitle: {
    fontSize: '0.8rem',
    opacity: 0.8,
  },
  main: {
    flex: 1,
    maxWidth: '1200px',
    margin: '0 auto',
    width: '100%',
    padding: '2rem 1.5rem',
  },
  footer: {
    background: 'var(--color-gray-900)',
    color: 'var(--color-gray-300)',
    textAlign: 'center',
    padding: '1rem',
    fontSize: '0.8rem',
    marginTop: 'auto',
  },
  errorBanner: {
    background: 'var(--color-danger-light)',
    color: 'var(--color-danger)',
    padding: '0.75rem 1.25rem',
    borderRadius: 'var(--radius)',
    marginBottom: '1rem',
    fontSize: '0.875rem',
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
}

function App() {
  const {
    storeReport,
    isUploading,
    isLoading,
    uploadProgress,
    uploadResult,
    error,
    expandedStore,
    handleUpload,
    loadStoreReport,
    toggleStore,
  } = useCnab()

  useEffect(() => {
    loadStoreReport()
  }, [loadStoreReport])

  return (
    <div style={styles.app}>
      <header style={styles.header}>
        <div style={styles.headerInner}>
          <span style={styles.logo}>💳</span>
          <div style={styles.headerText}>
            <h1 style={styles.headerTitle}>CNAB Importer</h1>
            <p style={styles.headerSubtitle}>Importador de movimentações financeiras</p>
          </div>
        </div>
      </header>

      <main style={styles.main}>
        <FileUpload
          onUpload={handleUpload}
          isUploading={isUploading}
          uploadProgress={uploadProgress}
          uploadResult={uploadResult}
          error={error}
        />

        <StoreList
          storeReport={storeReport}
          isLoading={isLoading}
          onRefresh={loadStoreReport}
          expandedStore={expandedStore}
          onToggleStore={toggleStore}
        />
      </main>

      <footer style={styles.footer}>
        <p>CNAB Importer — Desafio Técnico &copy; {new Date().getFullYear()}</p>
      </footer>
    </div>
  )
}

export default App
