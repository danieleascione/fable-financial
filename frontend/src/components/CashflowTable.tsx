import type { MonthlyCashflow } from '../api'
import { money } from '../format'

export function CashflowTable({ months }: { months: MonthlyCashflow[] }) {
  if (months.length === 0) return <p className="empty">No cashflow in this range.</p>
  return (
    <table className="cashflow">
      <thead>
        <tr>
          <th>Month</th>
          <th>In</th>
          <th>Out</th>
          <th>Net</th>
          <th>Running</th>
        </tr>
      </thead>
      <tbody>
        {months.map((row) => (
          <tr key={row.month}>
            <td>{row.month}</td>
            <td className="positive">{money(row.moneyIn)}</td>
            <td className="negative">{money(row.moneyOut)}</td>
            <td>{money(row.net)}</td>
            <td>{money(row.cumulative)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
