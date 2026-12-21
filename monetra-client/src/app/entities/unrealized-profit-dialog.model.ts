import { Currency } from './enums/currency.enum';
import { InvestmentType } from './enums/investment-type.enum';

/** Unrealized result of active investments in one currency. */
export interface UnrealizedProfitTotal {
  currency: Currency;
  purchaseValue: number;
  currentValue: number;
  profit: number;
  profitPercent: number;
}

/** Unrealized result of active investments of one type in one currency. */
export interface UnrealizedProfitItem extends UnrealizedProfitTotal {
  type: InvestmentType;
}
