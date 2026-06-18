import type { NetWorth } from '../api'
import { money } from '../format'

export function NetWorthCard({ netWorth }: { netWorth: NetWorth | null }) {
  if (!netWorth) return <p className="empty">Loading…</p>
  return (
    <dl className="stats">
      <div className="stat headline">
        <dt>Net worth</dt>
        <dd>{money(netWorth.netWorth)}</dd>
      </div>
      <div className="stat positive">
        <dt>Assets</dt>
        <dd>{money(netWorth.assets)}</dd>
      </div>
      <div className="stat negative">
        <dt>Liabilities</dt>
        <dd>{money(netWorth.liabilities)}</dd>
      </div>
    </dl>
  )
}
