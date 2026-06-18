import { render, screen } from '@testing-library/react'
import App from '../App'
import type {
  Account,
  AllocationSlice,
  FinanceApi,
  IncomeStatement,
  MonthlyCashflow,
  NetWorth,
} from '../api'

/**
 * The frontend test DSL. Tests arrange a stubbed FinanceApi port with builders and
 * render the dashboard against it — no fetch mocking, no implementation details.
 */

export function financeApi(overrides: Partial<FinanceApi> = {}): FinanceApi {
  return {
    accounts: async () => [],
    incomeStatement: async (month) => statementOf(month, '0.00', '0.00', '0.00'),
    cashflow: async () => [],
    netWorth: async () => netWorthOf('0.00', '0.00', '0.00'),
    assetAllocation: async () => [],
    ...overrides,
  }
}

export const netWorthOf = (assets: string, liabilities: string, netWorth: string): NetWorth => ({
  assets,
  liabilities,
  netWorth,
})

export const statementOf = (
  month: string,
  income: string,
  expenses: string,
  net: string,
): IncomeStatement => ({ month, income, expenses, net })

export const slice = (assetClass: string, value: string, percentage: string): AllocationSlice => ({
  assetClass,
  value,
  percentage,
})

export const monthFlow = (
  month: string,
  moneyIn: string,
  moneyOut: string,
  net: string,
  cumulative: string,
): MonthlyCashflow => ({ month, moneyIn, moneyOut, net, cumulative })

export const account = (name: string, type: string, balance: string): Account => ({
  name,
  type,
  balance,
})

export function renderDashboard(api: FinanceApi, month: string = '2026-05'): typeof screen {
  render(<App api={api} initialMonth={month} />)
  return screen
}
