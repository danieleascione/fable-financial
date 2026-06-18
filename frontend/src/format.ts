const gbp = new Intl.NumberFormat('en-GB', { style: 'currency', currency: 'GBP' })

/** Formats a backend decimal string ("3200.00") for display ("£3,200.00"). */
export function money(amount: string): string {
  return gbp.format(Number(amount))
}

/** The current month as ISO yyyy-MM. */
export function currentMonth(today: Date = new Date()): string {
  return `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}`
}

/** Shifts an ISO yyyy-MM month by a number of months (negative = into the past). */
export function shiftMonth(month: string, delta: number): string {
  const [year, monthOfYear] = month.split('-').map(Number)
  const zeroBased = year * 12 + (monthOfYear - 1) + delta
  const shiftedYear = Math.floor(zeroBased / 12)
  const shiftedMonth = (zeroBased % 12) + 1
  return `${shiftedYear}-${String(shiftedMonth).padStart(2, '0')}`
}
