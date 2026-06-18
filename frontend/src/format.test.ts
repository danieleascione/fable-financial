import { describe, expect, it } from 'vitest'
import { money, shiftMonth } from './format'

describe('money formatting', () => {
  it('formats backend decimal strings as GBP', () => {
    expect(money('3200.00')).toBe('£3,200.00')
    expect(money('-1400.50')).toBe('-£1,400.50')
  })
})

describe('month arithmetic', () => {
  it('shifts months within a year', () => {
    expect(shiftMonth('2026-06', -1)).toBe('2026-05')
  })

  it('shifts months across year boundaries', () => {
    expect(shiftMonth('2026-02', -5)).toBe('2025-09')
    expect(shiftMonth('2025-11', 3)).toBe('2026-02')
  })
})
