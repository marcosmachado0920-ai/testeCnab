import { render, screen, fireEvent } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, it, expect, vi } from 'vitest'
import { StoreList } from './StoreList'

const mockStoreReport = [
  {
    storeName: 'BAR DO JOÃO',
    storeOwner: 'JOÃO MACEDO',
    balance: -142.00,
    transactions: [
      {
        id: 1,
        type: 3,
        description: 'Financiamento',
        nature: 'Saída',
        sign: '-',
        occurrenceDate: '2019-03-01',
        occurrenceTime: '15:34:53',
        amount: 142.00,
        signedAmount: -142.00,
        cpf: '096.***.***-17',
        card: '4753****3153',
        storeOwner: 'JOÃO MACEDO',
        storeName: 'BAR DO JOÃO',
      },
    ],
  },
  {
    storeName: 'MERCADO DA AVENIDA',
    storeOwner: 'MARCOS PEREIRA',
    balance: 350.00,
    transactions: [
      {
        id: 2,
        type: 6,
        description: 'Vendas',
        nature: 'Entrada',
        sign: '+',
        occurrenceDate: '2019-03-01',
        occurrenceTime: '12:32:00',
        amount: 350.00,
        signedAmount: 350.00,
        cpf: '845.***.***-07',
        card: '8723****9987',
        storeOwner: 'MARCOS PEREIRA',
        storeName: 'MERCADO DA AVENIDA',
      },
    ],
  },
]

describe('StoreList', () => {
  const defaultProps = {
    storeReport: [],
    isLoading: false,
    onRefresh: vi.fn(),
    expandedStore: null,
    onToggleStore: vi.fn(),
  }

  it('deve renderizar mensagem de lista vazia quando sem dados', () => {
    render(<StoreList {...defaultProps} />)

    expect(screen.getByText(/Nenhuma movimentação importada ainda/)).toBeInTheDocument()
  })

  it('deve renderizar lista de lojas', () => {
    render(<StoreList {...defaultProps} storeReport={mockStoreReport} />)

    expect(screen.getByText('🏪 BAR DO JOÃO')).toBeInTheDocument()
    expect(screen.getByText('🏪 MERCADO DA AVENIDA')).toBeInTheDocument()
  })

  it('deve exibir saldo de cada loja', () => {
    render(<StoreList {...defaultProps} storeReport={mockStoreReport} />)

    expect(screen.getByText(/-R\$\s*142,00/)).toBeInTheDocument()
    expect(screen.getByText(/\+R\$\s*350,00/)).toBeInTheDocument()
  })

  it('deve chamar onToggleStore ao clicar em uma loja', async () => {
    const onToggleStore = vi.fn()
    render(<StoreList {...defaultProps} storeReport={mockStoreReport} onToggleStore={onToggleStore} />)

    const storeHeader = screen.getByRole('button', { name: /Expandir detalhes da loja BAR DO JOÃO/i })
    await userEvent.click(storeHeader)

    expect(onToggleStore).toHaveBeenCalledWith('BAR DO JOÃO')
  })

  it('deve exibir transações quando loja está expandida', () => {
    render(
      <StoreList
        {...defaultProps}
        storeReport={mockStoreReport}
        expandedStore="BAR DO JOÃO"
      />
    )

    expect(screen.getByText('Financiamento')).toBeInTheDocument()
    expect(screen.getByText('Saída')).toBeInTheDocument()
  })

  it('deve mostrar estado de carregamento', () => {
    render(<StoreList {...defaultProps} isLoading={true} />)

    expect(screen.getByText(/Carregando dados/)).toBeInTheDocument()
  })

  it('deve chamar onRefresh ao clicar no botão Atualizar', async () => {
    const onRefresh = vi.fn()
    render(<StoreList {...defaultProps} onRefresh={onRefresh} />)

    const refreshBtn = screen.getByRole('button', { name: /Atualizar lista de lojas/i })
    await userEvent.click(refreshBtn)

    expect(onRefresh).toHaveBeenCalled()
  })

  it('deve mostrar contagem correta de lojas no subtítulo', () => {
    render(<StoreList {...defaultProps} storeReport={mockStoreReport} />)

    expect(screen.getByText('2 loja(s) encontrada(s)')).toBeInTheDocument()
  })
})
