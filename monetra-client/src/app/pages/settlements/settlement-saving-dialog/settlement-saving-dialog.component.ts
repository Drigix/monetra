import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, FormControl, FormGroup, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { TranslateService } from '@ngx-translate/core';
import { ConfirmationService } from 'primeng/api';
import { DynamicDialogConfig, DynamicDialogRef } from 'primeng/dynamicdialog';
import { Currency } from '@entities/enums/currency.enum';
import { InvestmentType } from '@entities/enums/investment-type.enum';
import { PriceSourceKind } from '@entities/enums/price-source-kind.enum';
import { ValuationKind } from '@entities/enums/valuation-kind.enum';
import { Instrument } from '@entities/instrument.model';
import { Investment, InvestmentValuationFields } from '@entities/investment.model';
import { ProblemDetail } from '@entities/problem-detail.model';
import { SharedMessage } from '@entities/shared-message.model';
import { InvestmentService } from '@services/investment.service';
import { MarketDataService } from '@services/market-data.service';
import { SharedMessageService } from '@services/shared-message.service';
import { DateUtil } from '@shared/date/date.util';
import { StringUtils } from '@shared/utils/string.utils';
import {
  capitalizationList,
  INVESTMENT_TYPE_RULES,
  investmentTypeList,
  priceSourceList
} from 'src/app/models/constans/investment-type.const';
import { DropdownItem } from 'src/app/models/dropdown-item.model';

export interface InvestmentDialogResult {
  save: boolean;
  sold?: boolean;
}

@Component({
  selector: 'app-settlement-saving-dialog',
  templateUrl: './settlement-saving-dialog.component.html',
  styleUrls: ['./settlement-saving-dialog.component.scss'],
  standalone: false
})
export class SettlementSavingDialogComponent implements OnInit {

  readonly currencies = Object.values(Currency);

  formGroup!: FormGroup;
  saleForm!: FormGroup;
  /** Unit price set by hand; outside formGroup, so saving the investment does not validate it. */
  readonly manualPrice = new FormControl<number | null>(null, [Validators.required, Validators.min(0)]);
  investment?: Investment;
  sellMode = false;
  saving = false;

  investmentTypes: DropdownItem[] = [];
  priceSources: DropdownItem[] = [];
  capitalizations: DropdownItem[] = [];
  instruments: Instrument[] = [];

  private readonly formBuilder = inject(FormBuilder);
  private readonly ref = inject(DynamicDialogRef);
  private readonly config = inject(DynamicDialogConfig);
  private readonly investmentService = inject(InvestmentService);
  private readonly marketDataService = inject(MarketDataService);
  private readonly confirmationService = inject(ConfirmationService);
  private readonly translateService = inject(TranslateService);
  private readonly sharedMessageService = inject(SharedMessageService);


  ngOnInit(): void {
    if (this.config.data.clickType === 'edit') {
      this.investment = this.config.data.selectedSettlement;
    }
    this.investmentTypes = this.translate(investmentTypeList());
    this.capitalizations = this.translate(capitalizationList());
    this.createForms();
    if (this.investment) {
      this.fillForms(this.investment);
    }
    this.onTypeChange();
  }

  get isEdit(): boolean {
    return !!this.investment;
  }

  get type(): InvestmentType | null {
    return this.formGroup.get('type')!.value;
  }

  get isMarket(): boolean {
    return this.valuationKind() === ValuationKind.MARKET;
  }

  get isInterest(): boolean {
    return this.valuationKind() === ValuationKind.INTEREST;
  }

  get usesInstrument(): boolean {
    return this.isMarket && this.formGroup.get('priceSource')!.value === PriceSourceKind.INSTRUMENT;
  }

  get usesLink(): boolean {
    return this.isMarket && this.formGroup.get('priceSource')!.value === PriceSourceKind.LINK;
  }

  /** The purchase value means the principal for bonds and deposits and the amount for cash. */
  get purchaseValueLabel(): string {
    if (this.isInterest) {
      return 'investment.principal';
    }
    return this.isMarket || !this.type ? 'investment.purchaseValue' : 'investment.cashAmount';
  }

  get canSell(): boolean {
    return !!this.investment?.sellable;
  }

  get canRefreshPrice(): boolean {
    return this.investment?.priceSource === PriceSourceKind.LINK;
  }

  /** The server accepts a hand-set price only for market investments with the manual price source. */
  get canSetManualPrice(): boolean {
    return this.investment?.priceSource === PriceSourceKind.MANUAL;
  }

  /** Called when the type changes: offers its price sources and shows only its fields. */
  onTypeChange(): void {
    const rule = this.type ? INVESTMENT_TYPE_RULES[this.type] : null;
    this.priceSources = this.translate(priceSourceList(rule?.priceSources ?? []));

    const priceSource = this.formGroup.get('priceSource')!;
    if (rule && !rule.priceSources.includes(priceSource.value)) {
      priceSource.setValue(rule.priceSources[0] ?? null);
    }
    this.updateControls();
    if (this.isMarket) {
      this.loadInstruments();
    }
  }

  onPriceSourceChange(): void {
    this.updateControls();
  }

  /**
   * Takes the price currency from the instrument (its prices come in that currency)
   * and suggests the instrument name as the description when it is still empty.
   */
  onInstrumentChange(): void {
    const instrument = this.instruments.find(i => i.code === this.formGroup.get('instrumentCode')!.value);
    if (!instrument) {
      return;
    }
    this.formGroup.get('priceCurrency')!.setValue(instrument.currency);
    const description = this.formGroup.get('description')!;
    if (StringUtils.isEmpty(description.value)) {
      description.setValue(instrument.name);
    }
  }

  onSave(): void {
    if (this.saving) {
      return;
    }
    if (this.sellMode) {
      this.confirmSell();
    } else if (this.investment) {
      this.update(this.investment.id);
    } else {
      this.create();
    }
  }

  onCloseDialog(): void {
    if (this.sellMode) {
      this.sellMode = false;
    } else {
      this.ref.close();
    }
  }

  onSellClick(): void {
    this.sellMode = true;
  }

  onRefreshPriceClick(): void {
    const id = this.investment!.id;
    this.saving = true;
    this.investmentService.refreshLinkPrices([id]).subscribe({
      next: (res) => {
        this.saving = false;
        if (res.failed.includes(id)) {
          this.sharedMessageService.showErrorMessage(
            new SharedMessage('global.messages.error', 'investment.messages.refreshPriceFailed'));
        } else {
          this.sharedMessageService.showSuccessMessage(
            new SharedMessage('global.messages.success', 'settlement.messages.refreshPriceSuccess'));
          this.ref.close({ save: true });
        }
      },
      error: (err: HttpErrorResponse) => this.handleError(err)
    });
  }

  onSetManualPriceClick(): void {
    if (this.manualPrice.invalid || this.saving) {
      this.manualPrice.markAsTouched();
      return;
    }
    this.saving = true;
    this.investmentService.setManualPrice(this.investment!.id, {
      unitPrice: this.manualPrice.value!,
      currency: this.investment!.priceCurrency ?? this.investment!.currency
    }).subscribe({
      next: () => {
        this.sharedMessageService.showSuccessMessage(
          new SharedMessage('global.messages.success', 'investment.messages.manualPriceSaved'));
        this.ref.close({ save: true });
      },
      error: (err: HttpErrorResponse) => this.handleError(err)
    });
  }

  /** Server error message for the control, if any. */
  serverError(controlName: string): string | null {
    const form = this.sellMode ? this.saleForm : this.formGroup;
    return form.get(controlName)?.errors?.['server'] ?? null;
  }

  private createForms(): void {
    this.formGroup = this.formBuilder.group({
      type: new FormControl<InvestmentType | null>(null, Validators.required),
      description: new FormControl<string>('', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]),
      linkUrl: new FormControl<string | null>(null, Validators.maxLength(300)),
      purchaseDate: new FormControl<Date>(new Date(), Validators.required),
      currency: new FormControl<Currency>(Currency.PLN, Validators.required),
      purchaseValue: new FormControl<number | null>(null, [Validators.required, Validators.min(0.01)]),
      // market
      averagePurchasePrice: new FormControl<number | null>(null, Validators.required),
      priceCurrency: new FormControl<Currency>(Currency.PLN, Validators.required),
      priceSource: new FormControl<PriceSourceKind | null>(null, Validators.required),
      instrumentCode: new FormControl<string | null>(null, Validators.required),
      priceRefreshUrl: new FormControl<string | null>(null, [Validators.required, Validators.maxLength(300)]),
      // bonds and deposits
      annualRate: new FormControl<number | null>(null, [Validators.required, Validators.min(0), Validators.max(100)]),
      capitalization: new FormControl<string | null>(null, Validators.required),
      maturityDate: new FormControl<Date | null>(null, Validators.required)
    });
    this.saleForm = this.formBuilder.group({
      saleValue: new FormControl<number | null>(null, [Validators.required, Validators.min(0)]),
      saleDate: new FormControl<Date>(new Date(), Validators.required)
    });
  }

  private fillForms(investment: Investment): void {
    this.formGroup.patchValue({
      type: investment.type,
      description: investment.description,
      linkUrl: investment.linkUrl,
      purchaseDate: DateUtil.fromIsoDate(investment.purchaseDate),
      currency: investment.currency,
      purchaseValue: investment.purchaseValue,
      averagePurchasePrice: investment.averagePurchasePrice,
      priceCurrency: investment.priceCurrency ?? investment.currency,
      priceSource: investment.priceSource,
      instrumentCode: investment.instrumentCode,
      priceRefreshUrl: investment.priceRefreshUrl,
      annualRate: investment.annualRate,
      capitalization: investment.capitalization,
      maturityDate: investment.maturityDate ? DateUtil.fromIsoDate(investment.maturityDate) : null
    });
    this.saleForm.patchValue({ saleValue: investment.currentValue });
    this.manualPrice.setValue(investment.lastUnitPrice);
  }

  /**
   * Hidden fields are disabled, so they are not validated. When editing, the server does not allow
   * changing the type, currency, price currency, price source and instrument, so these stay disabled.
   */
  private updateControls(): void {
    this.setEnabled('type', !this.isEdit);
    this.setEnabled('currency', !this.isEdit);
    this.setEnabled('averagePurchasePrice', this.isMarket);
    // an instrument sets the price currency itself
    this.setEnabled('priceCurrency', this.isMarket && !this.usesInstrument && !this.isEdit);
    this.setEnabled('priceSource', this.isMarket && !this.isEdit);
    this.setEnabled('instrumentCode', this.usesInstrument && !this.isEdit);
    this.setEnabled('priceRefreshUrl', this.usesLink);
    this.setEnabled('annualRate', this.isInterest);
    this.setEnabled('capitalization', this.isInterest);
    this.setEnabled('maturityDate', this.isInterest);
  }

  private setEnabled(controlName: string, enabled: boolean): void {
    const control = this.formGroup.get(controlName)!;
    if (enabled) {
      control.enable({ emitEvent: false });
    } else {
      control.disable({ emitEvent: false });
    }
  }

  private create(): void {
    const value = this.formGroup.getRawValue();
    this.saving = true;
    this.investmentService.createInvestment({
      type: value.type,
      description: value.description.trim(),
      linkUrl: StringUtils.isEmpty(value.linkUrl) ? null : value.linkUrl.trim(),
      purchaseDate: DateUtil.simpleDateFormatter(value.purchaseDate),
      ...this.valuationFields(value)
    }).subscribe({
      next: () => this.ref.close({ save: true }),
      error: (err: HttpErrorResponse) => this.handleError(err)
    });
  }

  private update(id: string): void {
    const value = this.formGroup.getRawValue();
    this.saving = true;
    this.investmentService.updateInvestment(id, {
      description: value.description.trim(),
      linkUrl: StringUtils.isEmpty(value.linkUrl) ? null : value.linkUrl.trim(),
      purchaseDate: DateUtil.simpleDateFormatter(value.purchaseDate),
      ...this.valuationFields(value)
    }).subscribe({
      next: () => this.ref.close({ save: true }),
      error: (err: HttpErrorResponse) => this.handleError(err)
    });
  }

  /** Valuation fields of the request; fields that do not belong to the type are sent as null. */
  private valuationFields(value: any): InvestmentValuationFields {
    return {
      currency: value.currency,
      purchaseValue: value.purchaseValue,
      averagePurchasePrice: this.isMarket ? value.averagePurchasePrice : null,
      priceCurrency: this.isMarket ? value.priceCurrency : null,
      priceSource: this.isMarket ? value.priceSource : null,
      instrumentCode: this.usesInstrument ? value.instrumentCode : null,
      priceRefreshUrl: this.usesLink ? value.priceRefreshUrl : null,
      annualRate: this.isInterest ? value.annualRate : null,
      capitalization: this.isInterest ? value.capitalization : null,
      maturityDate: this.isInterest ? DateUtil.simpleDateFormatter(value.maturityDate) : null
    };
  }

  private confirmSell(): void {
    const id = this.investment!.id;
    const value = this.saleForm.getRawValue();
    this.confirmationService.confirm({
      header: this.translateService.instant('global.header.confirm'),
      message: this.translateService.instant('settlement.messages.sellConfirmation'),
      icon: 'pi pi-info-circle',
      acceptIcon: 'pi pi-check',
      rejectIcon: 'pi pi-times',
      rejectButtonStyleClass: 'p-button-text',
      accept: () => {
        this.saving = true;
        this.investmentService.sellInvestment(id, {
          saleValue: value.saleValue,
          saleDate: DateUtil.simpleDateFormatter(value.saleDate),
          currency: this.investment!.currency
        }).subscribe({
          next: () => this.ref.close({ save: true, sold: true }),
          error: (err: HttpErrorResponse) => this.handleError(err)
        });
      },
      key: 'mainDialog'
    });
  }

  private loadInstruments(): void {
    const instrumentType = INVESTMENT_TYPE_RULES[this.type!].instrumentType ?? undefined;
    this.marketDataService.getInstruments(instrumentType).subscribe({
      next: (res) => this.instruments = res,
      error: (err) => console.error(err)
    });
  }

  /** Shows field violations under the controls and the error detail in a toast. */
  private handleError(err: HttpErrorResponse): void {
    this.saving = false;
    const problem: ProblemDetail | null = err.error && typeof err.error === 'object' ? err.error : null;
    const form = this.sellMode ? this.saleForm : this.formGroup;
    problem?.violations?.forEach(violation => {
      const control = form.get(violation.field);
      control?.setErrors({ ...(control.errors ?? {}), server: violation.message });
      control?.markAsTouched();
    });
    this.sharedMessageService.showErrorMessage(
      new SharedMessage('global.messages.error', problem?.detail ?? 'global.messages.errorDetails'));
  }

  private valuationKind(): ValuationKind | null {
    return this.type ? INVESTMENT_TYPE_RULES[this.type].valuationKind : null;
  }

  private translate(items: DropdownItem[]): DropdownItem[] {
    return items.map(item => new DropdownItem(this.translateService.instant(item.name), item.value));
  }
}
