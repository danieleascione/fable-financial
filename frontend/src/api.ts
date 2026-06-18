/**
 * The frontend's port to the backend. Components depend on this interface, never on
 * fetch directly — production wires in the HTTP adapter below, tests wire in a stub.
 * Amounts are exact decimal strings in the base currency, as sent by the backend.
 */

export interface Account {
  name: string
  type: string
  balance: string
}

export interface IncomeStatement {
  month: string
  income: string
  expenses: string
  net: string
}

export interface MonthlyCashflow {
  month: string
  moneyIn: string
  moneyOut: string
  net: string
  cumulative: string
}

export interface NetWorth {
  assets: string
  liabilities: string
  netWorth: string
}

export interface AllocationSlice {
  assetClass: string
  value: string
  percentage: string
}

export interface FinanceApi {
  accounts(): Promise<Account[]>
  incomeStatement(month: string): Promise<IncomeStatement>
  cashflow(from: string, to: string): Promise<MonthlyCashflow[]>
  netWorth(): Promise<NetWorth>
  assetAllocation(): Promise<AllocationSlice[]>
}

export function httpFinanceApi(baseUrl: string = '/api'): FinanceApi {
  async function get<T>(path: string): Promise<T> {
    const response = await fetch(`${baseUrl}${path}`)
    if (!response.ok) {
      throw new Error(`GET ${path} failed with ${response.status}`)
    }
    return response.json() as Promise<T>
  }

  const month = encodeURIComponent
  return {
    accounts: () => get('/accounts'),
    incomeStatement: (m) => get(`/reports/income-statement?month=${month(m)}`),
    cashflow: (from, to) => get(`/reports/cashflow?from=${month(from)}&to=${month(to)}`),
    netWorth: () => get('/reports/net-worth'),
    assetAllocation: () => get('/reports/asset-allocation'),
  }
}
