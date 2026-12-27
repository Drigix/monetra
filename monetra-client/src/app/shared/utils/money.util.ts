import { Currency } from '@entities/enums/currency.enum';

export class MoneyUtil {

  /** Whole amount in the Polish format, e.g. "15 940 zł"; signed adds a plus to positive amounts. */
  static format(value: number, currency: string = Currency.PLN, signed = false): string {
    return new Intl.NumberFormat('pl-PL', {
      style: 'currency',
      currency,
      currencyDisplay: 'narrowSymbol',
      maximumFractionDigits: 0,
      useGrouping: true,
      signDisplay: signed ? 'exceptZero' : 'auto'
    }).format(value);
  }

  /** Amount in thousands with one decimal place, e.g. 1290 as "1,3". */
  static formatThousands(value: number, signed = false): string {
    return new Intl.NumberFormat('pl-PL', {
      minimumFractionDigits: 1,
      maximumFractionDigits: 1,
      signDisplay: signed ? 'exceptZero' : 'auto'
    }).format(value / 1000);
  }
}
