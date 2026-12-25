import { CurrencyPipe } from '@angular/common';
import { Component, EventEmitter, inject, Input, LOCALE_ID, OnChanges, Output } from '@angular/core';
import { Settlement } from '@entities/settlement.model';
import { SettlementCategoryOption } from '@entities/settlement-category.model';
import { ButtonClickType } from '@entities/types/button-click.types';
import { EmitSettlementPreviewType } from '@entities/types/emit-types';
import { PriceType } from '@entities/types/price.types';
import { Investment } from '@entities/investment.model';
import { PriceSourceKind } from '@entities/enums/price-source-kind.enum';
import { Currency } from '@entities/enums/currency.enum';
import { InvestmentSummaryUtil } from '@shared/utils/investment-summary.util';

@Component({
  selector: 'app-settlement-preview',
  templateUrl: './settlement-preview.component.html',
  styleUrls: ['./settlement-preview.component.scss'],
  standalone: false
})
export class SettlementPreviewComponent implements OnChanges {

  @Input() settlements: (Settlement | Investment)[] = [];
  @Input() selectedSettlement?: Settlement | Investment;
  @Input() priceType?: PriceType;
  @Input() categories?: Map<string, SettlementCategoryOption>;

  @Output() emitButtonClick = new EventEmitter<EmitSettlementPreviewType>();

  handleSettlements: (Settlement | Investment)[] = [];
  searchInput?: string;

  private readonly currencyPipe = new CurrencyPipe(inject(LOCALE_ID));

  ngOnChanges(): void {
    this.settlements = [...this.settlements];
    this.handleSettlements = [...this.settlements];
  }

  onSettlementSelected(settlement: Settlement | Investment) {
    this.selectedSettlement = settlement;
  }

  onButtonClick(clickType: ButtonClickType): void {
    this.emitButtonClick.emit({ buttonClickType: clickType, settlement: this.selectedSettlement!, priceType: this.priceType! });
  }

  onFilterChange(event: any): void {
    if (this.searchInput && this.searchInput.length > 0) {
      const searchValue = this.searchInput.toLowerCase();
      this.settlements = this.handleSettlements.filter(hs => hs.description?.toLowerCase()?.includes(searchValue));
    } else {
      this.settlements = this.handleSettlements;
    }
  }

  getTitle(): number {
    return Math.round(this.countAllPrices());
  }

  /**
   * Legend of the fieldset: the sum in PLN; for investments in other currencies their sums are added
   * after a plus, e.g. "12 000 zł + 300 $" (amounts in different currencies are not added up).
   */
  getLegend(): string {
    if (this.priceType !== 'save') {
      return this.formatCurrency(this.getTitle(), Currency.PLN);
    }
    const sums = InvestmentSummaryUtil.currentValueByCurrency(this.settlements as Investment[]);
    let legend = this.formatCurrency(sums.get(Currency.PLN) ?? 0, Currency.PLN);
    sums.forEach((sum, currency) => {
      if (currency !== Currency.PLN) {
        legend += ' + ' + this.formatCurrency(sum, currency);
      }
    });
    return legend;
  }

  getComponentStyle(style: string): string {
    let string = style;
    switch (this.priceType) {
      case 'in': string += 'in';
        break;
      case 'out': string += 'out';
        break;
      case 'save': string += 'save';
        break;
    }
    return string;
  }

  getPriceColor(style: string): string {
    let string = style;
    switch (this.priceType) {
      case 'in': string = string.replace('?', 'in');
        break;
      case 'out': string = string.replace('?', 'out');
        break;
      case 'save': string = string.replace('?', 'save');
        break;
    }
    return string;
  }

  getPriceIcon(): string {
    let string = '';
    switch (this.priceType) {
      case 'in': string = 'pi pi-plus';
        break;
      case 'out': string = 'pi pi-minus';
        break;
      case 'save': string = 'pi pi-percentage';
        break;
    }
    return string;
  }

  getPriceType(): string {
    return this.priceType!;
  }

  /** Sum of the entries; for investments only those in PLN. */
  countAllPrices(): number {
    let sum = 0;
    this.settlements
      .filter(settlement => this.getCurrency(settlement) === Currency.PLN)
      .forEach(settlement => sum += this.getValue(settlement));
    return sum;
  }

  /** Value of one entry: amount for incomes/expenses, current value for investments. */
  getValue(settlement: Settlement | Investment): number {
    if (this.priceType === 'save') {
      return (settlement as Investment).currentValue ?? 0;
    }
    return (settlement as Settlement).amount ?? 0;
  }

  /** Currency of one entry. */
  getCurrency(settlement: Settlement | Investment): string {
    return settlement.currency ?? Currency.PLN;
  }

  /** Unrealized result of an investment, null for incomes and expenses. */
  getProfit(settlement: Settlement | Investment): Investment | null {
    return this.priceType === 'save' ? settlement as Investment : null;
  }

  /** Category of an income or expense, if it has one and the categories are already loaded. */
  getCategory(settlement: Settlement | Investment): SettlementCategoryOption | undefined {
    const categoryId = this.priceType === 'save' ? null : (settlement as Settlement).categoryId;
    return categoryId ? this.categories?.get(categoryId) : undefined;
  }

  /** False for entries created from an investment sale (read only). */
  isEditable(settlement?: Settlement | Investment): boolean {
    if (!settlement) {
      return false;
    }
    return this.priceType === 'save' || (settlement as Settlement).editable !== false;
  }

  goToLink(linkUrl: string): void {
    window.open(linkUrl, "_blank");
  }

  isRefreshDisabled(): boolean {
    return this.priceType !== 'save' || !this.selectedSettlement
      || (this.selectedSettlement as Investment).priceSource !== PriceSourceKind.LINK;
  }

  private formatCurrency(value: number, currency: string): string {
    return this.currencyPipe.transform(Math.round(value), currency, 'symbol-narrow', '1.0-0') ?? `${value} ${currency}`;
  }
}
