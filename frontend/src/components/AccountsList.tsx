import type { Account } from '../api'
import { money } from '../format'

export function AccountsList({ accounts }: { accounts: Account[] }) {
  if (accounts.length === 0) return <p className="empty">No accounts synced yet.</p>
  return (
    <ul className="accounts">
      {accounts.map((account) => (
        <li key={account.name}>
          <span className="label">
            {account.name} <small>({account.type})</small>
          </span>
          <span className="value">{money(account.balance)}</span>
        </li>
      ))}
    </ul>
  )
}
