import { Component, inject, OnInit, viewChild } from '@angular/core';
import { Settlement } from '@entities/settlement.model';
import { EmitSettlementPreviewType } from '@entities/types/emit-types';
import { DateUtil } from '@shared/date/date.util';
import { DialogService } from 'primeng/dynamicdialog';
import { SettlementDialogComponent } from './settlement-dialog/settlement-dialog.component';
import { SettlementsService } from '@services/settlement.service';
import { SummarizeSettlement } from '@entities/summarize-settlement.model';
import { ConfirmationService, ConfirmEventType } from 'primeng/api';
import { SettlementSavingDialogComponent } from './settlement-saving-dialog/settlement-saving-dialog.component';
import { SettlementSavingService } from '@services/settlement-saving.service';
import { SettlementSaving } from '@entities/settlement-saving.model';
import { SettlementSavingEnum } from '@entities/enums/settlement-saving.enum';
import { TranslateService } from "@ngx-translate/core";
import { SettlementPreviewComponent } from "@shared/components/settlement-preview/settlement-preview.component";
import {
  SoldInvestmentDialogComponent
} from "@pages/settlements/sold-investment-dialog/sold-investment-dialog.component";
import { ButtonClickType } from "@entities/types/button-click.types";
import { PriceType } from "@entities/types/price.types";
import { SharedMessageService } from "@services/shared-message.service";
import { SharedMessage } from "@entities/shared-message.model";
import { SettlementYearChartComponent } from "@shared/components/settlement-year-chart/settlement-year-chart.component";
import { ProfitLineChartComponent } from "@shared/components/profit-line-chart/profit-line-chart.component";
import {
  UnrealizedProfitDialogComponent
} from "@pages/settlements/unrealized-profit-dialog/unrealized-profit-dialog.component";
import { UnrealizedProfitDialogModel } from "@entities/unrealized-profit-dialog.model";
import { SettlementChartDataWrapperModel } from '@entities/settlement-chart-data-wrapper.model';
import { CompareYearsDialogComponent } from './compare-years-dialog/compare-years-dialog.component';
import { BehaviorSubject, catchError, combineLatest, distinctUntilChanged, map, Observable, of, shareReplay, switchMap } from 'rxjs';
import { SettlementType } from '@entities/enums/settlement-type.enum';
import { UpdateScope } from '@entities/enums/update-scope.enum';
import { SettlementSummaryService } from '@services/settlement-summary.service';
import { SettlementChartMapper } from '@shared/charts/mapper/settlement-chart.mapper';
import { MonthlySettlementSummary } from '@entities/settlement-summary.model';

@Component({
  selector: 'app-settlements',
  templateUrl: './settlements.component.html',
  styleUrls: ['./settlements.component.scss'],
  standalone: false
})
export class SettlementsComponent implements OnInit {

  settlementSavingComponent = viewChild.required(SettlementPreviewComponent);
  stockComponent = viewChild.required(SettlementYearChartComponent);
  goldComponent = viewChild.required(SettlementYearChartComponent);
  silverComponent = viewChild.required(SettlementYearChartComponent);
  bondsAndDepositComponent = viewChild.required(ProfitLineChartComponent);

  settlements: Settlement[] = [];
  settlementsIn: Settlement[] = [];
  settlementsOut: Settlement[] = [];
  settlementsSaving: SettlementSaving[] = [];
  summarizeProfitGoldPrices: SummarizeSettlement[] = [];
  summarizeProfitSilverPrices: SummarizeSettlement[] = [];
  settlementChartDataWrapperModel: SettlementChartDataWrapperModel = new SettlementChartDataWrapperModel();
  /** Month chosen in the top date changer. */
  date = new Date();

  private readonly dialogService = inject(DialogService);
  private readonly settlementsService = inject(SettlementsService);
  private readonly settlementsSavingService = inject(SettlementSavingService);
  private readonly confirmationService = inject(ConfirmationService);
  private readonly translateService = inject(TranslateService);
  private readonly sharedMessageService = inject(SharedMessageService);
  private readonly settlementSummaryService = inject(SettlementSummaryService);
  private readonly chartMapper = inject(SettlementChartMapper);

  // ----- Income / expense summaries ---------------------------------------------------------

  /** Month (yyyy-MM) chosen in the top date changer; drives the month summary cards. */
  private readonly selectedSummaryMonth$ = new BehaviorSubject<string>(DateUtil.toYearMonth(this.date));
  /** Year chosen in the date changer above the year chart; drives the income/expense year chart. */
  private readonly selectedYearChartYear$ = new BehaviorSubject<number>(this.date.getFullYear());
  /** Emits after entries were added, changed or deleted, so the summaries are fetched again. */
  private readonly settlementSummaryRefresh$ = new BehaviorSubject<void>(undefined);
  /** Monthly sums per year, shared by the month cards and the year chart (one request per year). */
  private readonly monthlySettlementSummaryCache = new Map<number, Observable<MonthlySettlementSummary[]>>();

  /** Income / expense / balance cards of the selected month. */
  readonly monthSummaryCards$ = combineLatest([
    this.selectedSummaryMonth$.pipe(distinctUntilChanged()),
    this.settlementSummaryRefresh$,
  ]).pipe(
    switchMap(([month]) => this.getMonthlySettlementSummary(DateUtil.fromYearMonth(month).getFullYear()).pipe(
      map(months => this.chartMapper.toMonthSummary(months, month)),
    )),
  );

  /** Bar chart with incomes and expenses of every month of the selected chart year. */
  readonly incomeExpenseYearChart$ = combineLatest([
    this.selectedYearChartYear$.pipe(distinctUntilChanged()),
    this.settlementSummaryRefresh$,
  ]).pipe(
    switchMap(([year]) => this.getMonthlySettlementSummary(year)),
    map(months => this.chartMapper.toYearBar(months)),
  );

  ngOnInit(): void {
    this.onDateChange(this.date);
    this.refreshData();
  }

  /** Reloads the investment charts (to be migrated to the investment module). */
  refreshData(): void {
    // this.loadProfitForBondsAndDepositsToChart(this.date);
    // this.loadSummarizeSavingTypePricesToChart(SettlementSavingEnum.STOCK);
    // this.loadSummarizeSavingTypePricesToChart(SettlementSavingEnum.GOLD);
    // this.loadSummarizeSavingTypePricesToChart(SettlementSavingEnum.SILVER);
    // this.loadSummarizeSavingTypePricesToChart(SettlementSavingEnum.CRYPTO);
    // this.loadProfitSavintgTypePrices(SettlementSavingEnum.GOLD);
    // this.loadProfitSavintgTypePrices(SettlementSavingEnum.SILVER);
  }

  /** Top date changer: entries and summary cards of the month. The year chart is not affected. */
  onDateChange(date: Date): void {
    this.date = date;
    this.selectedSummaryMonth$.next(DateUtil.toYearMonth(date));
    this.loadSettlements();
    // this.loadSavingSettlements(DateUtil.getLastDayOfMonth(date));
    // this.loadSummarizeSettlementsSaving(DateUtil.getLastDayOfMonth(date));
  }

  /** Date changer above the year chart: only the income/expense year chart. */
  onYearChartYearChange(date: Date): void {
    this.selectedYearChartYear$.next(date.getFullYear());
  }

  /** Drops the cached sums and fetches the summaries again (after entries changed). */
  refreshSettlementSummaries(): void {
    this.monthlySettlementSummaryCache.clear();
    this.settlementSummaryRefresh$.next();
  }

  /** Loads the entries of the selected month. */
  loadSettlements(): void {
    this.settlementsService.getSettlementsBetweenDates(this.date, this.date).subscribe({
      next: (res) => {
        this.settlements = res;
        this.settlementsIn = this.settlements.filter(s => s.type === SettlementType.IN);
        this.settlementsOut = this.settlements.filter(s => s.type === SettlementType.OUT);
      },
      error: (err) => {
        console.log(err);
      }
    });
  }

  loadSavingSettlements(toDate: string): void {
    this.settlementsSavingService.getSettlementsSavingToDate(toDate).subscribe({
      next: (res) => {
        this.settlementsSaving = res;
      },
      error: (err) => {
        console.log(err);
      }
    });
  }

  loadSummarizeSettlementsSaving(toDate: string): void {
    this.settlementsSavingService.getSummarizeSettlementsSavingToChart(toDate).subscribe({
      next: (res) => {
        this.settlementChartDataWrapperModel.summarizeSavingSettlements = res;
      },
      error: (err) => {
        console.error(err);
      }
    });
  }

  loadSummarizeSavingTypePricesToChart(settlementSavingEnum: SettlementSavingEnum): void {
    this.settlementsSavingService.getSummarizePricesToChart(settlementSavingEnum).subscribe({
      next: (res) => {
        switch (settlementSavingEnum) {
          case SettlementSavingEnum.STOCK: {
            this.settlementChartDataWrapperModel.summarizeActionsPricesChartDataset = res;
            break;
          }
          case SettlementSavingEnum.GOLD: {
            this.settlementChartDataWrapperModel.summarizeGoldPricesChartDataset = res;
            break;
          }
          case SettlementSavingEnum.SILVER: {
            this.settlementChartDataWrapperModel.summarizeSilverPricesChartDataset = res;
            break;
          }
          case SettlementSavingEnum.CRYPTO: {
            this.settlementChartDataWrapperModel.summarizeCryptoPricesChartDataset = res;
            break;
          }
        }
      },
      error: (err) => {
        console.log(err);
      }
    });
  }

  loadProfitSavintgTypePrices(settlementSavingEnum: SettlementSavingEnum): void {
    this.settlementsSavingService.getProfitSavingTypePrices(settlementSavingEnum).subscribe({
      next: (res) => {
        switch (settlementSavingEnum) {
          case SettlementSavingEnum.GOLD: {
            this.summarizeProfitGoldPrices = res;
            break;
          }
          case SettlementSavingEnum.SILVER: {
            this.summarizeProfitSilverPrices = res;
            break;
          }
        }
      },
      error: (err) => {
        console.log(err);
      }
    });
  }

  loadProfitForBondsAndDepositsToChart(date: Date): void {
    this.settlementsSavingService.getProfitForBondsAndDeposits(date.getFullYear()).subscribe({
      next: (res) => {
        this.settlementChartDataWrapperModel.profitBondsAndDepositsChartDataset = res;
      },
      error: (err) => {
        console.error(err);
      }
    });
  }

  openDialog(emitSettlementPreviewType: EmitSettlementPreviewType): void {
    switch (emitSettlementPreviewType.buttonClickType) {
      case 'refresh': {
        this.onRefreshPriceClick([(emitSettlementPreviewType?.settlement as SettlementSaving)?._id!]);
        break;
      }
      case 'unrealized-profit': {
        this.onUnrealizedProfitClick();
        break;
      }
      case 'delete': {
        if (emitSettlementPreviewType.priceType !== 'save') {
          this.confirmDeleteSettlement(emitSettlementPreviewType.settlement as Settlement);
          break;
        }
        this.confirmationService.confirm({
          message: this.translateService.instant('global.questions.deleteConfirmation'),
          header: this.translateService.instant('global.header.confirm'),
          icon: 'pi pi-info-circle',
          acceptIcon: "pi pi-check",
          rejectIcon: "none",
          rejectButtonStyleClass: "p-button-text",
          accept: () => {
            this.deleteSettlementSaving((emitSettlementPreviewType.settlement as SettlementSaving)._id!);
          },
          key: 'mainDialog'
        });
        break;
      }
      case 'add':
      case 'edit': {
        if (emitSettlementPreviewType.priceType === 'save') {
          this.openSettlementSaveDialog(emitSettlementPreviewType);
        } else {
          this.openSettlementDialog(emitSettlementPreviewType);
        }
        break;
      }
    }
  }

  onSettlementYearChartActionButtonClicked(buttonClickType: ButtonClickType): void {
    switch (buttonClickType) {
      case 'sold-stock': {
        this.openSoldInvestmentDialog(SettlementSavingEnum.STOCK);
        break;
      }
      case 'compare-years': {
        this.compareYears();
        break;
      }
    }
  }

  private openSoldInvestmentDialog(savingType: SettlementSavingEnum): void {
    const ref = this.dialogService.open(SoldInvestmentDialogComponent, {
      header: this.translateService.instant('global.header.soldStock'),
      data: {
        savingType: savingType,
        year: this.date.getFullYear()
      },
      closable: true,
      width: '50%',
      focusOnShow: false
    });
  }

  private compareYears(savingType?: SettlementSavingEnum): void {
    const ref = this.dialogService.open(CompareYearsDialogComponent, {
      header: this.translateService.instant('global.header.settlementCompareYears'),
      data: {
        savingType: savingType
      },
      closable: true,
      width: '50%',
      focusOnShow: false
    });
  }

  /**
   * Asks for confirmation. For an entry of a series the user chooses between this month only
   * and the whole series; closing the dialog cancels the delete.
   */
  private confirmDeleteSettlement(settlement: Settlement): void {
    if (!settlement.editable) {
      return;
    }
    const baseOptions = {
      header: this.translateService.instant('global.header.confirm'),
      icon: 'pi pi-info-circle',
      key: 'mainDialog'
    };
    if (settlement.seriesId) {
      this.confirmationService.confirm({
        ...baseOptions,
        message: this.translateService.instant('settlement.messages.deleteSeriesQuestion'),
        acceptLabel: this.translateService.instant('settlement.buttons.deleteSeries'),
        rejectLabel: this.translateService.instant('settlement.buttons.deleteSingle'),
        acceptIcon: 'pi pi-trash',
        rejectIcon: 'none',
        rejectButtonStyleClass: 'p-button-outlined',
        accept: () => this.deleteSettlement(settlement.id, UpdateScope.SERIES),
        reject: (type: ConfirmEventType) => {
          if (type === ConfirmEventType.REJECT) {
            this.deleteSettlement(settlement.id, UpdateScope.SINGLE);
          }
        }
      });
    } else {
      this.confirmationService.confirm({
        ...baseOptions,
        message: this.translateService.instant('global.questions.deleteConfirmation'),
        acceptIcon: 'pi pi-check',
        rejectIcon: 'none',
        rejectButtonStyleClass: 'p-button-text',
        accept: () => this.deleteSettlement(settlement.id, UpdateScope.SINGLE)
      });
    }
  }

  deleteSettlement(id: string, scope: UpdateScope = UpdateScope.SINGLE): void {
    this.settlementsService.deleteSettlement(id, scope).subscribe({
      next: () => {
        this.loadSettlements();
        this.refreshSettlementSummaries();
      },
      error: (err) => {
        console.log(err);
        this.sharedMessageService.showErrorMessage(
          new SharedMessage('global.messages.error', err?.error?.detail ?? 'global.messages.errorDetails'));
      }
    });
  }

  deleteSettlementSaving(id: string): void {
    this.settlementsSavingService.deleteSettlementSaving(id).subscribe({
      next: (res) => {
        const toDate = DateUtil.getLastDayOfMonth(this.date);
        this.loadSavingSettlements(toDate);
        this.loadSummarizeSettlementsSaving(toDate);
      },
      error: (err) => {
        console.log(err);
      }
    });
  }

  onDialogResponse(res: any): void {
    if (res?.save) {
      this.loadSettlements();
      this.refreshSettlementSummaries();
    }
  }

  onSavingDialogResponse(res: any): void {
    this.settlementSavingComponent().selectedSettlement = undefined;
    if (res?.save) {
      const toDate = DateUtil.getLastDayOfMonth(this.date);
      this.loadSavingSettlements(toDate);
      this.refreshData();
    }
    if (res?.sell) {
      // a sale creates a settlement entry with its profit or loss
      this.loadSettlements();
      this.refreshSettlementSummaries();
    }
  }

  private openSettlementDialog(emitSettlementPreviewType: EmitSettlementPreviewType): void {
    const settlement = emitSettlementPreviewType.settlement as Settlement | undefined;
    if (emitSettlementPreviewType.buttonClickType === 'edit' && (!settlement || !settlement.editable)) {
      return;
    }
    const ref = this.dialogService.open(SettlementDialogComponent, {
      header: this.getSettlementDialogHeader(emitSettlementPreviewType.buttonClickType, emitSettlementPreviewType.priceType),
      data: {
        clickType: emitSettlementPreviewType.buttonClickType,
        selectedSettlement: emitSettlementPreviewType.settlement,
        priceType: emitSettlementPreviewType.priceType,
        date: this.date
      },
      closable: true,
      width: '50%',
      focusOnShow: false
    });
    ref?.onClose.subscribe(res => this.onDialogResponse(res));
  }

  private openSettlementSaveDialog(emitSettlementPreviewType: EmitSettlementPreviewType): void {
    const ref = this.dialogService.open(SettlementSavingDialogComponent, {
      header: this.getSettlementDialogHeader(emitSettlementPreviewType.buttonClickType, emitSettlementPreviewType.priceType),
      data: {
        clickType: emitSettlementPreviewType.buttonClickType,
        selectedSettlement: emitSettlementPreviewType.settlement,
        priceType: emitSettlementPreviewType.priceType,
        date: this.date,
      },
      closable: true,
      width: '50%',
      focusOnShow: false
    });
    ref?.onClose.subscribe(res => this.onSavingDialogResponse(res));
  }

  private onRefreshPriceClick(ids: string[]): void {
    this.settlementsSavingService.refreshPrices(ids).subscribe({
      next: (res) => {
        this.sharedMessageService.showSuccessMessage(new SharedMessage('global.messages.success', 'settlement.messages.refreshPriceSuccess'));
        const toDate = DateUtil.getLastDayOfMonth(this.date);
        this.loadSavingSettlements(toDate);
        this.refreshData();
      },
      error: (err) => {
        this.sharedMessageService.showErrorMessage(new SharedMessage('global.messages.error', 'global.messages.errorDetails'));
      }
    })
  }

  private onUnrealizedProfitClick(): void {
    const noneSavingTypePrize = this.settlementsSaving.filter(s => s.savingType! === 'none').reduce((sum, s) => sum + s.price!, 0);
    const unrealizedProfitData = [
      new UnrealizedProfitDialogModel('stock', this.stockComponent().summarizePrizesLeft, this.stockComponent().summarizePrizesRight),
      new UnrealizedProfitDialogModel('gold', this.goldComponent().summarizePrizesLeft, this.goldComponent().summarizePrizesRight),
      new UnrealizedProfitDialogModel('silver', this.silverComponent().summarizePrizesLeft, this.silverComponent().summarizePrizesRight),
      new UnrealizedProfitDialogModel('bonds', this.bondsAndDepositComponent().summarizePrizesLeft, this.bondsAndDepositComponent().summarizePrizesRight),
      new UnrealizedProfitDialogModel('none', noneSavingTypePrize, noneSavingTypePrize),
    ]
    const ref = this.dialogService.open(UnrealizedProfitDialogComponent, {
      header: this.translateService.instant('global.header.unrealizedProfit'),
      data: {
        unrealizedProfitData: unrealizedProfitData
      },
      closable: true,
      width: '50%',
      focusOnShow: false
    });
  }

  private getSettlementDialogHeader(buttonClickType: ButtonClickType, priceType: PriceType): string {
    let header = this.translateService.instant('global.header.addSettlementInHeader');
    if (buttonClickType === 'add') {
      if (priceType === 'in') {
        header = this.translateService.instant('global.header.addSettlementInHeader');
      } else if (priceType === 'out') {
        header = this.translateService.instant('global.header.addSettlementOutHeader');
      } else if (priceType === 'save') {
        header = this.translateService.instant('global.header.addSettlementSaveHeader');
      }
    } else if (buttonClickType === 'edit') {
      if (priceType === 'in') {
        header = this.translateService.instant('global.header.editSettlementInHeader');
      } else if (priceType === 'out') {
        header = this.translateService.instant('global.header.editSettlementOutHeader');
      } else if (priceType === 'save') {
        header = this.translateService.instant('global.header.editSettlementSaveHeader');
      }
    }
    return header;
  }

  /** Monthly sums of the year; requests for the same year are shared until the next refresh. */
  private getMonthlySettlementSummary(year: number): Observable<MonthlySettlementSummary[]> {
    let summary$ = this.monthlySettlementSummaryCache.get(year);
    if (!summary$) {
      summary$ = this.settlementSummaryService.getMonthly(year).pipe(
        catchError(() => {
          // do not keep a failed request, the next change tries again
          this.monthlySettlementSummaryCache.delete(year);
          return of([]);
        }),
        shareReplay(1),
      );
      this.monthlySettlementSummaryCache.set(year, summary$);
    }
    return summary$;
  }
}
