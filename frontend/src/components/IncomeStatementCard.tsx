import type { IncomeStatement } from '../api'
import { money } from '../format'

export function IncomeStatementCard({ statement }: { statement: IncomeStatement | null }) {
  if (!statement) return <p className="empty">Loading…</p>
  return (
    <dl className="stats">
      <div className="stat positive">
        <dt>Income</dt>
        <dd>{money(statement.income)}</dd>
      </div>
      <div className="stat negative">
        <dt>Expenses</dt>
        <dd>{money(statement.expenses)}</dd>
      </div>
      <div className="stat headline">
        <dt>Net</dt>
        <dd>{money(statement.net)}</dd>
      </div>
    </dl>
  )
}
