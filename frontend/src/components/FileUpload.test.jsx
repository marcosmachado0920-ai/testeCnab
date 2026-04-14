import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, it, expect, vi, beforeEach } from 'vitest'
import { FileUpload } from './FileUpload'

describe('FileUpload', () => {
  const defaultProps = {
    onUpload: vi.fn(),
    isUploading: false,
    uploadProgress: 0,
    uploadResult: null,
    error: null,
  }

  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('deve renderizar o componente de upload corretamente', () => {
    render(<FileUpload {...defaultProps} />)

    expect(screen.getByText('📁 Importar Arquivo CNAB')).toBeInTheDocument()
    expect(screen.getByText(/Selecione ou arraste/)).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /Importar arquivo/i })).toBeDisabled()
  })

  it('deve mostrar o nome do arquivo após seleção', async () => {
    render(<FileUpload {...defaultProps} />)

    const file = new File(['linha1\nlinha2'], 'CNAB.txt', { type: 'text/plain' })
    const input = screen.getByTestId('file-input')

    await userEvent.upload(input, file)

    expect(screen.getByText('CNAB.txt')).toBeInTheDocument()
  })

  it('deve habilitar o botão de submit após selecionar arquivo', async () => {
    render(<FileUpload {...defaultProps} />)

    const file = new File(['content'], 'CNAB.txt', { type: 'text/plain' })
    const input = screen.getByTestId('file-input')

    await userEvent.upload(input, file)

    const submitBtn = screen.getByRole('button', { name: /Importar arquivo/i })
    expect(submitBtn).not.toBeDisabled()
  })

  it('deve chamar onUpload ao clicar no botão de submit', async () => {
    const onUpload = vi.fn().mockResolvedValue(undefined)
    render(<FileUpload {...defaultProps} onUpload={onUpload} />)

    const file = new File(['content'], 'CNAB.txt', { type: 'text/plain' })
    const input = screen.getByTestId('file-input')
    await userEvent.upload(input, file)

    const submitBtn = screen.getByRole('button', { name: /Importar arquivo/i })
    await userEvent.click(submitBtn)

    expect(onUpload).toHaveBeenCalledWith(file)
  })

  it('deve mostrar estado de uploading', () => {
    render(<FileUpload {...defaultProps} isUploading={true} uploadProgress={45} />)

    expect(screen.getByText(/Enviando... 45%/)).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /Importando/i })).toBeDisabled()
  })

  it('deve exibir mensagem de sucesso após importação', () => {
    const result = {
      importedCount: 21,
      errorCount: 0,
      message: 'Importação concluída: 21 registros importados, 0 erros.',
    }
    render(<FileUpload {...defaultProps} uploadResult={result} />)

    expect(screen.getByRole('status')).toHaveTextContent(/21 registros importados/)
  })

  it('deve exibir mensagem de erro quando falha na importação', () => {
    render(<FileUpload {...defaultProps} error="Falha na importação: arquivo inválido" />)

    expect(screen.getByRole('alert')).toHaveTextContent(/arquivo inválido/)
  })

  it('deve remover arquivo ao clicar no botão de remoção', async () => {
    render(<FileUpload {...defaultProps} />)

    const file = new File(['content'], 'CNAB.txt', { type: 'text/plain' })
    const input = screen.getByTestId('file-input')
    await userEvent.upload(input, file)

    expect(screen.getByText('CNAB.txt')).toBeInTheDocument()

    const removeBtn = screen.getByRole('button', { name: /Remover arquivo/i })
    await userEvent.click(removeBtn)

    expect(screen.queryByText('CNAB.txt')).not.toBeInTheDocument()
  })
})
