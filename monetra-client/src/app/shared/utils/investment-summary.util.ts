import { Currency } from '@entities/enums/currency.enum';
import { Investment } from '@entities/investment.model';
import { UnrealizedProfitItem, UnrealizedProfitTotal } from '@entities/unrealized-profit-dialog.model';

/** Sums of the active investment list, computed in the client. */
export class InvestmentSummaryUtil {

  /** Purchase and current value per investment type and currency. */
  static sumByType(investments: Investment[]): UnrealizedProfitItem[] {
    const items: UnrealizedProfitItem[] = [];
    for (const investment of investments) {
      let item = items.find(i => i.type === investment.type && i.currency === investment.currency);
      if (!item) {
        item = { type: investment.type, currency: investment.currency, purchaseValue: 0, currentValue: 0, profit: 0, profitPercent: 0 };
        items.push(item);
      }
      item.purchaseValue += investment.purchaseValue;
      item.currentValue += investment.currentValue;
    }
    items.forEach(item => InvestmentSummaryUtil.calculateProfit(item));
    return items;
  }

  /** Purchase and current value of all types per currency. */
  static sumByCurrency(items: UnrealizedProfitItem[]): UnrealizedProfitTotal[] {
    const totals: UnrealizedProfitTotal[] = [];
    for (const item of items) {
      let total = totals.find(t => t.currency === item.currency);
      if (!total) {
        total = { currency: item.currency, purchaseValue: 0, currentValue: 0, profit: 0, profitPercent: 0 };
        totals.push(total);
      }
      total.purchaseValue += item.purchaseValue;
      total.currentValue += item.currentValue;
    }
    totals.forEach(total => InvestmentSummaryUtil.calculateProfit(total));
    return totals;
  }

  /** Current value of the investments per currency. */
  static currentValueByCurrency(investments: Investment[]): Map<Currency, number> {
    const sums = new Map<Currency, number>();
    for (const investment of investments) {
      sums.set(investment.currency, (sums.get(investment.currency) ?? 0) + investment.currentValue);
    }
    return sums;
  }

  private static calculateProfit(sum: UnrealizedProfitTotal): void {
    sum.profit = sum.currentValue - sum.purchaseValue;
    sum.profitPercent = sum.purchaseValue > 0 ? sum.profit / sum.purchaseValue * 100 : 0;
  }
}
