import { Component, inject, OnDestroy, OnInit } from '@angular/core';
import { AbstractControl, FormBuilder, FormControl, FormGroup, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Currency } from '@entities/enums/currency.enum';
import { SettlementType } from '@entities/enums/settlement-type.enum';
import { UpdateScope } from '@entities/enums/update-scope.enum';
import { ProblemDetail } from '@entities/problem-detail.model';
import { CreateSettlementRequest, Settlement, UpdateSettlementRequest } from '@entities/settlement.model';
import { ButtonClickType } from '@entities/types/button-click.types';
import { PriceType } from '@entities/types/price.types';
import { SharedMessage } from '@entities/shared-message.model';
import { SettlementsService } from '@services/settlement.service';
import { SharedMessageService } from '@services/shared-message.service';
import { DateUtil } from '@shared/date/date.util';
import { DynamicDialogConfig, DynamicDialogRef } from 'primeng/dynamicdialog';
import { Subscription } from 'rxjs';
import { SettlementCategory, SettlementCategoryOption } from '@entities/settlement-category.model';
import { SettlementCategoriesService } from '@services/settlement-category.service';
import { SettlementCategoryUtil } from '@shared/utils/settlement-category.util';
import { TranslateService } from '@ngx-translate/core';

/** Form fields the server can report violations for. */
const SERVER_FIELDS = ['description', 'linkUrl', 'amount', 'currency', 'dateFrom', 'dateTo', 'categoryId'];

/** dateFrom must not be after dateTo (compared by month). */
const monthRangeValidator: ValidatorFn = (group: AbstractControl): ValidationErrors | null => {
  const dateFrom: Date | null = group.get('dateFrom')?.value;
  const dateTo: Date | null = group.get('dateTo')?.value;
  if (!dateFrom || !dateTo || group.get('dateTo')?.disabled) {
    return null;
  }
  return DateUtil.toYearMonth(dateFrom) > DateUtil.toYearMonth(dateTo) ? { monthRange: true } : null;
};

@Component({
  selector: 'app-settlement-dialog',
  templateUrl: './settlement-dialog.component.html',
  styleUrls: ['./settlement-dialog.component.scss'],
  standalone: false
})
export class SettlementDialogComponent implements OnInit, OnDestroy {

  readonly currencies = Object.values(Currency);

  formGroup!: FormGroup;
  date = new Date();
  type: SettlementType = SettlementType.IN;
  dialogType?: ButtonClickType;
  settlement?: Settlement;
  saving = false;
  settlementCategories: SettlementCategoryOption[] = [];

  private scopeSubscription?: Subscription;
  private readonly settlementsService = inject(SettlementsService);
  private readonly settlementCategoriesService = inject(SettlementCategoriesService);
  private readonly sharedMessageService = inject(SharedMessageService);
  private readonly translateService = inject(TranslateService);
  private readonly formBuilder = inject(FormBuilder);
  private readonly ref = inject(DynamicDialogRef);
  private readonly config = inject(DynamicDialogConfig);

  ngOnInit(): void {
    this.dialogType = this.config.data.clickType;
    this.type = SettlementDialogComponent.toSettlementType(this.config.data.priceType);
    this.date = this.config.data.date ?? new Date();
    if (this.dialogType === 'copy') {
      this.settlement = this.copySettlement;
    } else if (this.dialogType === 'edit') {
      this.settlement = this.config.data.selectedSettlement;
    } else {
      this.settlement = undefined;
    }
    this.createFormGroup();
    this.loadPageValues();
    this.loadSettlementCategories();
  }

  ngOnDestroy(): void {
    this.scopeSubscription?.unsubscribe();
  }

  /** True when the edited entry belongs to a series, so the user can change the whole series. */
  get isSeries(): boolean {
    return !!this.settlement?.seriesId;
  }

  get copySettlement(): Settlement {
    const settlement: Settlement = this.config.data.selectedSettlement;
    return { ...settlement, seriesId: null };
  }

  loadPageValues(): void {
    if (this.settlement) {
      const period = this.dialogType === 'copy' ? new Date() : DateUtil.fromYearMonth(this.settlement.period);
      this.formGroup.patchValue({
        description: this.settlement.description,
        linkUrl: this.settlement.linkUrl,
        amount: this.settlement.amount,
        currency: this.settlement.currency ?? Currency.PLN,
        dateFrom: period,
        dateTo: period,
        applyToSeries: false,
        categoryId: this.settlement.categoryId
      });
    }
  }

  createFormGroup(): void {
    this.scopeSubscription?.unsubscribe();
    this.formGroup = this.formBuilder.group({
      description: new FormControl<string>('', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]),
      linkUrl: new FormControl<string | null>(null, [Validators.maxLength(300)]),
      amount: new FormControl<number | null>(null, [Validators.required, Validators.min(0.01)]),
      currency: new FormControl<Currency>(Currency.PLN, Validators.required),
      dateFrom: new FormControl<Date>(this.date, Validators.required),
      dateTo: new FormControl<Date>(this.date, Validators.required),
      applyToSeries: new FormControl<boolean>(false, { nonNullable: true }),
      categoryId: new FormControl<string | null>(null)
    }, { validators: monthRangeValidator });

    if (this.dialogType === 'edit') {
      // With SINGLE scope the server ignores dateTo, so it is only enabled for the whole series
      this.updateDateToState(false);
      this.scopeSubscription = this.formGroup.get('applyToSeries')!.valueChanges
        .subscribe(applyToSeries => this.updateDateToState(applyToSeries));
    }
  }

  onCloseDialog(): void {
    this.ref.close();
  }

  onAddAnotherClicked(): void {
    this.onSave(true);
  }

  onSave(isAddAnother = false): void {
    if (this.formGroup.invalid || this.saving) {
      this.formGroup.markAllAsTouched();
      return;
    }
    if (this.dialogType === 'add' || this.dialogType === 'copy') {
      this.createSettlement(isAddAnother);
    } else if (this.dialogType === 'edit' && this.settlement) {
      this.updateSettlement(this.settlement.id);
    }
  }

  /** Server error message for the control, if any. */
  serverError(controlName: string): string | null {
    return this.formGroup.get(controlName)?.errors?.['server'] ?? null;
  }

  private createSettlement(isAddAnother: boolean): void {
    const value = this.formGroup.getRawValue();
    const request: CreateSettlementRequest = {
      type: this.type,
      dateFrom: DateUtil.toYearMonth(value.dateFrom),
      dateTo: DateUtil.toYearMonth(value.dateTo),
      description: value.description.trim(),
      linkUrl: SettlementDialogComponent.blankToNull(value.linkUrl),
      amount: value.amount,
      currency: value.currency,
      categoryId: value.categoryId
    };
    this.saving = true;
    this.settlementsService.createSettlement(request).subscribe({
      next: () => {
        this.saving = false;
        if (isAddAnother) {
          // keep dates and currency, clear the rest for the next entry
          this.formGroup.reset({
            description: '',
            linkUrl: null,
            amount: null,
            currency: value.currency,
            dateFrom: value.dateFrom,
            dateTo: value.dateTo,
            applyToSeries: false
          });
        } else {
          this.ref.close({ save: true });
        }
      },
      error: (err: HttpErrorResponse) => this.handleError(err)
    });
  }

  private updateSettlement(settlementId: string): void {
    const value = this.formGroup.getRawValue();
    const scope = this.isSeries && value.applyToSeries ? UpdateScope.SERIES : UpdateScope.SINGLE;
    const request: UpdateSettlementRequest = {
      scope,
      dateFrom: DateUtil.toYearMonth(value.dateFrom),
      dateTo: scope === UpdateScope.SERIES ? DateUtil.toYearMonth(value.dateTo) : undefined,
      description: value.description.trim(),
      linkUrl: SettlementDialogComponent.blankToNull(value.linkUrl),
      amount: value.amount,
      currency: value.currency,
      categoryId: value.categoryId
    };
    this.saving = true;
    this.settlementsService.updateSettlement(settlementId, request).subscribe({
      next: () => {
        this.saving = false;
        this.ref.close({ save: true });
      },
      error: (err: HttpErrorResponse) => this.handleError(err)
    });
  }

  private updateDateToState(applyToSeries: boolean): void {
    const dateTo = this.formGroup.get('dateTo')!;
    if (applyToSeries) {
      dateTo.enable({ emitEvent: false });
    } else {
      dateTo.setValue(this.formGroup.get('dateFrom')!.value, { emitEvent: false });
      dateTo.disable({ emitEvent: false });
    }
    this.formGroup.updateValueAndValidity();
  }

  private loadSettlementCategories(): void {
    this.settlementCategoriesService.getAllSettlementCategories().subscribe({
      next: (categories: SettlementCategory[]) => {
        this.settlementCategories = SettlementCategoryUtil.toOptions(categories, this.translateService);
      },
      error: (err: HttpErrorResponse) => {
        this.sharedMessageService.showErrorMessage(
          new SharedMessage('global.messages.error', 'global.messages.errorDetails'));
      }
    });
  }

  /** Shows field violations under the controls and the error detail in a toast. */
  private handleError(err: HttpErrorResponse): void {
    this.saving = false;
    const problem: ProblemDetail | null = err.error && typeof err.error === 'object' ? err.error : null;
    problem?.violations?.forEach(violation => {
      if (SERVER_FIELDS.includes(violation.field)) {
        const control = this.formGroup.get(violation.field);
        control?.setErrors({ ...(control.errors ?? {}), server: violation.message });
        control?.markAsTouched();
      }
    });
    this.sharedMessageService.showErrorMessage(
      new SharedMessage('global.messages.error', problem?.detail ?? 'global.messages.errorDetails'));
  }

  private static toSettlementType(priceType: PriceType | undefined): SettlementType {
    return priceType === 'out' ? SettlementType.OUT : SettlementType.IN;
  }

  private static blankToNull(value: string | null | undefined): string | null {
    return value && value.trim().length > 0 ? value.trim() : null;
  }
}
