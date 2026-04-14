import React, { useRef, useState, useCallback } from 'react'

const styles = {
  card: {
    background: 'var(--color-white)',
    borderRadius: 'var(--radius-lg)',
    boxShadow: 'var(--shadow-md)',
    padding: '2rem',
    marginBottom: '1.5rem',
  },
  title: {
    fontSize: '1.25rem',
    fontWeight: 700,
    color: 'var(--color-gray-900)',
    marginBottom: '0.25rem',
  },
  subtitle: {
    fontSize: '0.875rem',
    color: 'var(--color-gray-500)',
    marginBottom: '1.5rem',
  },
  dropzone: (isDragging) => ({
    border: `2px dashed ${isDragging ? 'var(--color-primary)' : 'var(--color-gray-300)'}`,
    borderRadius: 'var(--radius)',
    padding: '2rem',
    textAlign: 'center',
    background: isDragging ? 'var(--color-primary-light)' : 'var(--color-gray-50)',
    cursor: 'pointer',
    transition: 'all 0.2s ease',
  }),
  icon: {
    fontSize: '2.5rem',
    marginBottom: '0.75rem',
    display: 'block',
  },
  dropText: {
    fontSize: '0.95rem',
    color: 'var(--color-gray-700)',
    marginBottom: '0.25rem',
  },
  dropHint: {
    fontSize: '0.8rem',
    color: 'var(--color-gray-500)',
  },
  fileInfo: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.75rem',
    padding: '0.75rem 1rem',
    background: 'var(--color-primary-light)',
    borderRadius: 'var(--radius)',
    marginTop: '1rem',
    fontSize: '0.875rem',
  },
  fileName: {
    fontWeight: 600,
    color: 'var(--color-primary-dark)',
    flex: 1,
  },
  removeBtn: {
    background: 'none',
    border: 'none',
    color: 'var(--color-gray-500)',
    fontSize: '1rem',
    padding: '0.25rem',
    lineHeight: 1,
  },
  submitBtn: (disabled) => ({
    marginTop: '1rem',
    width: '100%',
    padding: '0.75rem',
    background: disabled ? 'var(--color-gray-300)' : 'var(--color-primary)',
    color: 'var(--color-white)',
    border: 'none',
    borderRadius: 'var(--radius)',
    fontSize: '1rem',
    fontWeight: 600,
    cursor: disabled ? 'not-allowed' : 'pointer',
    transition: 'background 0.2s ease',
  }),
  progressWrap: {
    marginTop: '1rem',
  },
  progressBar: (value) => ({
    height: '8px',
    background: 'var(--color-gray-200)',
    borderRadius: '99px',
    overflow: 'hidden',
    marginTop: '0.5rem',
  }),
  progressFill: (value) => ({
    height: '100%',
    width: `${value}%`,
    background: 'var(--color-primary)',
    borderRadius: '99px',
    transition: 'width 0.3s ease',
  }),
  progressText: {
    fontSize: '0.8rem',
    color: 'var(--color-gray-500)',
  },
  result: (isError) => ({
    marginTop: '1rem',
    padding: '0.75rem 1rem',
    borderRadius: 'var(--radius)',
    background: isError ? 'var(--color-danger-light)' : 'var(--color-success-light)',
    color: isError ? 'var(--color-danger)' : 'var(--color-success)',
    fontSize: '0.875rem',
    fontWeight: 500,
  }),
}

export function FileUpload({ onUpload, isUploading, uploadProgress, uploadResult, error }) {
  const inputRef = useRef(null)
  const [selectedFile, setSelectedFile] = useState(null)
  const [isDragging, setIsDragging] = useState(false)

  const handleFile = useCallback((file) => {
    if (file && (file.name.endsWith('.txt') || file.name.endsWith('.cnab') || file.type === 'text/plain')) {
      setSelectedFile(file)
    } else {
      alert('Por favor, selecione um arquivo CNAB válido (.txt ou .cnab)')
    }
  }, [])

  const handleDrop = useCallback((e) => {
    e.preventDefault()
    setIsDragging(false)
    const file = e.dataTransfer.files[0]
    if (file) handleFile(file)
  }, [handleFile])

  const handleDragOver = useCallback((e) => {
    e.preventDefault()
    setIsDragging(true)
  }, [])

  const handleDragLeave = useCallback(() => {
    setIsDragging(false)
  }, [])

  const handleInputChange = useCallback((e) => {
    const file = e.target.files[0]
    if (file) handleFile(file)
  }, [handleFile])

  const handleSubmit = useCallback(async () => {
    if (!selectedFile || isUploading) return
    await onUpload(selectedFile)
  }, [selectedFile, isUploading, onUpload])

  const handleRemoveFile = useCallback(() => {
    setSelectedFile(null)
    if (inputRef.current) inputRef.current.value = ''
  }, [])

  return (
    <div style={styles.card}>
      <h2 style={styles.title}>📁 Importar Arquivo CNAB</h2>
      <p style={styles.subtitle}>Selecione ou arraste um arquivo CNAB para importar as movimentações financeiras.</p>

      <div
        style={styles.dropzone(isDragging)}
        onClick={() => inputRef.current?.click()}
        onDrop={handleDrop}
        onDragOver={handleDragOver}
        onDragLeave={handleDragLeave}
        role="button"
        aria-label="Área de upload do arquivo CNAB"
        tabIndex={0}
        onKeyDown={(e) => e.key === 'Enter' && inputRef.current?.click()}
      >
        <span style={styles.icon}>📂</span>
        <p style={styles.dropText}>
          {isDragging ? 'Solte o arquivo aqui' : 'Clique ou arraste o arquivo aqui'}
        </p>
        <p style={styles.dropHint}>Formatos aceitos: .txt, .cnab</p>
        <input
          ref={inputRef}
          type="file"
          accept=".txt,.cnab,text/plain"
          style={{ display: 'none' }}
          onChange={handleInputChange}
          data-testid="file-input"
        />
      </div>

      {selectedFile && (
        <div style={styles.fileInfo}>
          <span>📄</span>
          <span style={styles.fileName}>{selectedFile.name}</span>
          <span style={{ color: 'var(--color-gray-500)', fontSize: '0.8rem' }}>
            {(selectedFile.size / 1024).toFixed(1)} KB
          </span>
          <button
            style={styles.removeBtn}
            onClick={handleRemoveFile}
            aria-label="Remover arquivo"
          >✕</button>
        </div>
      )}

      {isUploading && (
        <div style={styles.progressWrap}>
          <span style={styles.progressText}>Enviando... {uploadProgress}%</span>
          <div style={styles.progressBar(uploadProgress)}>
            <div style={styles.progressFill(uploadProgress)} />
          </div>
        </div>
      )}

      <button
        style={styles.submitBtn(!selectedFile || isUploading)}
        onClick={handleSubmit}
        disabled={!selectedFile || isUploading}
        aria-label="Importar arquivo CNAB"
      >
        {isUploading ? '⏳ Importando...' : '⬆️ Importar arquivo'}
      </button>

      {uploadResult && !error && (
        <div style={styles.result(false)} role="status">
          ✅ {uploadResult.message}
          {uploadResult.errorCount > 0 && (
            <span> ({uploadResult.errorCount} linha(s) com erro ignoradas)</span>
          )}
        </div>
      )}

      {error && (
        <div style={styles.result(true)} role="alert">
          ❌ {error}
        </div>
      )}
    </div>
  )
}
