import { useState, useCallback } from 'react'
import { uploadCnabFile, fetchStoreReport } from '../services/api'

/**
 * Hook customizado que encapsula toda a lógica de estado
 * da aplicação CNAB (upload + relatório de lojas).
 */
export function useCnab() {
  const [storeReport, setStoreReport] = useState([])
  const [isUploading, setIsUploading] = useState(false)
  const [isLoading, setIsLoading] = useState(false)
  const [uploadProgress, setUploadProgress] = useState(0)
  const [uploadResult, setUploadResult] = useState(null)
  const [error, setError] = useState(null)
  const [expandedStore, setExpandedStore] = useState(null)

  const loadStoreReport = useCallback(async () => {
    setIsLoading(true)
    setError(null)
    try {
      const data = await fetchStoreReport()
      setStoreReport(data)
    } catch (err) {
      setError('Erro ao carregar relatório de lojas: ' + (err.response?.data || err.message))
    } finally {
      setIsLoading(false)
    }
  }, [])

  const handleUpload = useCallback(async (file) => {
    setIsUploading(true)
    setUploadProgress(0)
    setUploadResult(null)
    setError(null)

    try {
      const result = await uploadCnabFile(file, setUploadProgress)
      setUploadResult(result)
      await loadStoreReport()
    } catch (err) {
      const message = err.response?.data || err.message || 'Erro desconhecido'
      setError('Falha na importação: ' + message)
    } finally {
      setIsUploading(false)
      setUploadProgress(0)
    }
  }, [loadStoreReport])

  const toggleStore = useCallback((storeName) => {
    setExpandedStore(prev => prev === storeName ? null : storeName)
  }, [])

  return {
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
  }
}
