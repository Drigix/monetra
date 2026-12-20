import { Component, EventEmitter, Input, OnChanges, OnInit, Output } from '@angular/core';
import { Settlement } from '@entities/settlement.model';
import { ButtonClickType } from '@entities/types/button-click.types';
import { EmitSettlementPreviewType } from '@entities/types/emit-types';
import { PriceType } from '@entities/types/price.types';
import {SettlementSaving} from "@entities/settlement-saving.model";

@Component({
    selector: 'app-settlement-preview',
    templateUrl: './settlement-preview.component.html',
    styleUrls: ['./settlement-preview.component.scss'],
    standalone: false
})
export class SettlementPreviewComponent implements OnChanges {

  @Input() settlements: (Settlement | SettlementSaving)[] = [];
  @Input() selectedSettlement?: Settlement | SettlementSaving;
  @Input() priceType?: PriceType;

  @Output() emitButtonClick = new EventEmitter<EmitSettlementPreviewType>();

  handleSettlements: (Settlement | SettlementSaving)[] = [];
  searchInput?: string;

  constructor() { }

  ngOnChanges(): void {
    this.settlements = [...this.settlements];
    this.handleSettlements = [...this.settlements];
  }

  onSettlementSelected(settlement: Settlement | SettlementSaving) {
    this.selectedSettlement = settlement;
  }

  onButtonClick(clickType: ButtonClickType): void {
    this.emitButtonClick.emit({ buttonClickType: clickType, settlement: this.selectedSettlement!, priceType: this.priceType! });
  }

  onFilterChange(event: any): void {
    if(this.searchInput && this.searchInput.length > 0) {
      const searchValue = this.searchInput.toLowerCase();
      this.settlements = this.handleSettlements.filter(hs => hs.description?.toLowerCase()?.includes(searchValue));
    } else {
      this.settlements = this.handleSettlements;
    }
  }

  getTitle(): number {
    return Math.round(this.countAllPrices());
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

  countAllPrices(): number {
    let sum = 0;
    this.settlements.forEach((settlement) => {
      sum += this.getValue(settlement);
    });
    return sum;
  }

  /** Value of one entry: amount for incomes/expenses, price * amount for savings. */
  getValue(settlement: Settlement | SettlementSaving): number {
    if (this.priceType === 'save') {
      const saving = settlement as SettlementSaving;
      return (saving.price ?? 0) * (saving.amount ?? 1);
    }
    return (settlement as Settlement).amount ?? 0;
  }

  /** Currency of one entry; savings are shown in PLN as before. */
  getCurrency(settlement: Settlement | SettlementSaving): string {
    return this.priceType === 'save' ? 'PLN' : ((settlement as Settlement).currency ?? 'PLN');
  }

  /** False for entries created from an investment sale (read only). */
  isEditable(settlement?: Settlement | SettlementSaving): boolean {
    if (!settlement) {
      return false;
    }
    return this.priceType === 'save' || (settlement as Settlement).editable !== false;
  }

  goToLink(linkUrl: string): void {
    window.open(linkUrl, "_blank");
  }

  isRefreshDisabled(): boolean {
    return this.priceType !== 'save' || !this.selectedSettlement || !(this.selectedSettlement as SettlementSaving).refreshPriceUrl;
  }
}
