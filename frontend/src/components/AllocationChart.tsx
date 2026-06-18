import type { AllocationSlice } from '../api'
import { money } from '../format'

export function AllocationChart({ slices }: { slices: AllocationSlice[] }) {
  if (slices.length === 0) return <p className="empty">No assets yet.</p>
  return (
    <ul className="allocation">
      {slices.map((slice) => (
        <li key={slice.assetClass}>
          <span className="label">{slice.assetClass}</span>
          <span className="bar" aria-hidden="true">
            <span className="fill" style={{ width: `${slice.percentage}%` }} />
          </span>
          <span className="value">
            {money(slice.value)} · {slice.percentage}%
          </span>
        </li>
      ))}
    </ul>
  )
}
