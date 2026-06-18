import { useEffect, useState } from 'react'
import type {
  Account,
  AllocationSlice,
  FinanceApi,
  IncomeStatement,
  MonthlyCashflow,
  NetWorth,
} from './api'
import { currentMonth, shiftMonth } from './format'
import { AccountsList } from './components/AccountsList'
import { AllocationChart } from './components/AllocationChart'
import { CashflowTable } from './components/CashflowTable'
import { IncomeStatementCard } from './components/IncomeStatementCard'
import { NetWorthCard } from './components/NetWorthCard'

const CASHFLOW_MONTHS = 6

interface Props {
  api: FinanceApi
  initialMonth?: string
}

export default function App({ api, initialMonth }: Props) {
  const [month, setMonth] = useState(initialMonth ?? currentMonth())
  const [netWorth, setNetWorth] = useState<NetWorth | null>(null)
  const [allocation, setAllocation] = useState<AllocationSlice[]>([])
  const [accounts, setAccounts] = useState<Account[]>([])
  const [statement, setStatement] = useState<IncomeStatement | null>(null)
  const [cashflow, setCashflow] = useState<MonthlyCashflow[]>([])
  const [error, setError] = useState<string | null>(null)

  const reportError = (cause: unknown) =>
    setError(cause instanceof Error ? cause.message : String(cause))

  useEffect(() => {
    Promise.all([api.netWorth(), api.assetAllocation(), api.accounts()])
      .then(([worth, slices, synced]) => {
        setNetWorth(worth)
        setAllocation(slices)
        setAccounts(synced)
      })
      .catch(reportError)
  }, [api])

  useEffect(() => {
    Promise.all([api.incomeStatement(month), api.cashflow(shiftMonth(month, 1 - CASHFLOW_MONTHS), month)])
      .then(([incomeStatement, flows]) => {
        setStatement(incomeStatement)
        setCashflow(flows)
      })
      .catch(reportError)
  }, [api, month])

  return (
    <>
      <header>
        <h1>Personal Finance</h1>
        <label>
          Month{' '}
          <input
            type="month"
            value={month}
            onChange={(event) => setMonth(event.target.value)}
          />
        </label>
      </header>

      {error && (
        <div role="alert" className="error">
          Something went wrong talking to the backend: {error}
        </div>
      )}

      <main className="grid">
        <section>
          <h2>Net worth</h2>
          <NetWorthCard netWorth={netWorth} />
        </section>
        <section>
          <h2>Asset allocation</h2>
          <AllocationChart slices={allocation} />
        </section>
        <section>
          <h2>Income vs expenses — {month}</h2>
          <IncomeStatementCard statement={statement} />
        </section>
        <section className="wide">
          <h2>Cashflow — last {CASHFLOW_MONTHS} months</h2>
          <CashflowTable months={cashflow} />
        </section>
        <section>
          <h2>Accounts</h2>
          <AccountsList accounts={accounts} />
        </section>
      </main>
    </>
  )
}
