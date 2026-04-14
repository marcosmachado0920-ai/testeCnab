import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api',
  timeout: 30000,
})

/**
 * Envia o arquivo CNAB para importação no backend.
 * @param {File} file - Arquivo CNAB selecionado pelo usuário
 * @param {Function} onProgress - Callback para progresso do upload (0-100)
 * @returns {Promise<{totalLines, importedCount, errorCount, message}>}
 */
export async function uploadCnabFile(file, onProgress) {
  const formData = new FormData()
  formData.append('file', file)

  const response = await api.post('/transactions/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: (event) => {
      if (onProgress && event.total) {
        const percent = Math.round((event.loaded * 100) / event.total)
        onProgress(percent)
      }
    },
  })

  return response.data
}

/**
 * Busca o relatório de operações agrupadas por loja com saldo.
 * @returns {Promise<Array<{storeName, storeOwner, balance, transactions}>>}
 */
export async function fetchStoreReport() {
  const response = await api.get('/transactions/stores')
  return response.data
}

/**
 * Busca transações de uma loja específica.
 * @param {string} storeName - Nome da loja
 * @returns {Promise<Array<Transaction>>}
 */
export async function fetchStoreTransactions(storeName) {
  const response = await api.get(`/transactions/stores/${encodeURIComponent(storeName)}`)
  return response.data
}
