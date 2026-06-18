import { describe, expect, it } from 'vitest'
import {
  account,
  financeApi,
  monthFlow,
  netWorthOf,
  renderDashboard,
  slice,
  statementOf,
} from './test/dsl'

describe('the dashboard', () => {
  it('shows the net worth summary', async () => {
    const screen = renderDashboard(
      financeApi({
        netWorth: async () => netWorthOf('200000.00', '120000.00', '80000.00'),
      }),
    )

    expect(await screen.findByText('£80,000.00')).toBeInTheDocument()
    expect(screen.getByText('£200,000.00')).toBeInTheDocument()
    expect(screen.getByText('£120,000.00')).toBeInTheDocument()
  })

  it('shows the asset allocation largest first with percentages', async () => {
    const screen = renderDashboard(
      financeApi({
        assetAllocation: async () => [
          slice('PROPERTY', '150000.00', '75.0'),
          slice('EQUITIES', '40000.00', '20.0'),
          slice('CASH', '10000.00', '5.0'),
        ],
      }),
    )

    expect(await screen.findByText('PROPERTY')).toBeInTheDocument()
    expect(screen.getByText(/£150,000\.00 · 75\.0%/)).toBeInTheDocument()
    expect(screen.getByText(/£10,000\.00 · 5\.0%/)).toBeInTheDocument()
  })

  it('shows income vs expenses for the selected month', async () => {
    const screen = renderDashboard(
      financeApi({
        incomeStatement: async (month) => statementOf(month, '3200.00', '1485.50', '1714.50'),
      }),
      '2026-05',
    )

    expect(await screen.findByText('£1,714.50')).toBeInTheDocument()
    expect(screen.getByText('£3,200.00')).toBeInTheDocument()
    expect(screen.getByText('£1,485.50')).toBeInTheDocument()
  })

  it('lists monthly cashflow with a running total', async () => {
    const screen = renderDashboard(
      financeApi({
        cashflow: async () => [
          monthFlow('2026-04', '3200.00', '1400.00', '1800.00', '1800.00'),
          monthFlow('2026-05', '3200.00', '1700.00', '1500.00', '3300.00'),
        ],
      }),
    )

    expect(await screen.findByText('2026-04')).toBeInTheDocument()
    expect(screen.getByText('2026-05')).toBeInTheDocument()
    expect(screen.getByText('£3,300.00')).toBeInTheDocument()
  })

  it('shows the synced accounts', async () => {
    const screen = renderDashboard(
      financeApi({
        accounts: async () => [account('Everyday Current', 'CURRENT', '2350.00')],
      }),
    )

    expect(await screen.findByText(/Everyday Current/)).toBeInTheDocument()
    expect(screen.getByText('£2,350.00')).toBeInTheDocument()
  })

  it('reports backend failures instead of rendering a broken page', async () => {
    const screen = renderDashboard(
      financeApi({
        netWorth: async () => {
          throw new Error('backend unreachable')
        },
      }),
    )

    expect(await screen.findByRole('alert')).toHaveTextContent('backend unreachable')
  })
})
