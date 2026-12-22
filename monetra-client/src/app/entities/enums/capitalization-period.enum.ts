/** How often interest is added to the principal (server: CapitalizationPeriod). */
export enum CapitalizationPeriod {
  MONTHLY = 'MONTHLY',
  QUARTERLY = 'QUARTERLY',
  SEMI_ANNUAL = 'SEMI_ANNUAL',
  ANNUAL = 'ANNUAL',
  /** All interest is added once, on the maturity date. */
  AT_MATURITY = 'AT_MATURITY'
}
