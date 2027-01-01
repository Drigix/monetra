import { Component, inject, OnInit, viewChild } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { Settlement } from '@entities/settlement.model';
import { EmitSettlementPreviewType } from '@entities/types/emit-types';
import { SettlementCategoryOption } from '@entities/settlement-category.model';
import { SettlementCategoriesService } from '@services/settlement-category.service';
import { DateUtil } from '@shared/date/date.util';
import { SettlementCategoryUtil } from '@shared/utils/settlement-category.util';
import { DialogService } from 'primeng/dynamicdialog';
import { SettlementDialogComponent } from './settlement-dialog/settlement-dialog.component';
import { SettlementsService } from '@services/settlement.service';
import { ConfirmationService, ConfirmEventType } from 'primeng/api';
import { SettlementSavingDialogComponent } from './settlement-saving-dialog/settlement-saving-dialog.component';
import { InvestmentService } from '@services/investment.service';
import { Investment } from '@entities/investment.model';
import { InvestmentType } from '@entities/enums/investment-type.enum';
import { InvestmentDialogResult } from './settlement-saving-dialog/settlement-saving-dialog.component';
import { TranslateService } from "@ngx-translate/core";
import { SettlementPreviewComponent } from "@shared/components/settlement-preview/settlement-preview.component";
import {
  SoldInvestmentDialogComponent
} from "@pages/settlements/sold-investment-dialog/sold-investment-dialog.component";
import { ButtonClickType } from "@entities/types/button-click.types";
import { PriceType } from "@entities/types/price.types";
import { SharedMessageService } from "@services/shared-message.service";
import { SharedMessage } from "@entities/shared-message.model";
import {
  UnrealizedProfitDialogComponent
} from "@pages/settlements/unrealized-profit-dialog/unrealized-profit-dialog.component";
import { CompareYearsDialogComponent } from './compare-years-dialog/compare-years-dialog.component';
import { BehaviorSubject, catchError, combineLatest, distinctUntilChanged, map, Observable, of, shareReplay, switchMap } from 'rxjs';
import { SettlementType } from '@entities/enums/settlement-type.enum';
import { UpdateScope } from '@entities/enums/update-scope.enum';
import { SettlementSummaryService } from '@services/settlement-summary.service';
import { SettlementChartMapper } from '@shared/charts/mapper/settlement-chart.mapper';
import { MonthlySettlementSummary } from '@entities/group_query/settlement-summary.model';
import { InvestmentSummaryService } from '@services/investment-summary.service';
import { InvestmentChartMapper } from '@shared/charts/mapper/investment-chart.mapper';
import { InterestInvestmentMonthly, InvestmentTypeSummary, MarketPositionSummary } from '@entities/group_query/investment-summary.model';

@Component({
  selector: 'app-settlements',
  templateUrl: './settlements.component.html',
  styleUrls: ['./settlements.component.scss'],
  standalone: false
})
export class SettlementsComponent implements OnInit {

  settlementSavingComponent = viewChild.required<SettlementPreviewComponent>('settlementSavingComponent');

  settlements: Settlement[] = [];
  settlementsIn: Settlement[] = [];
  settlementsOut: Settlement[] = [];
  /** Month chosen in the top date changer. */
  date = new Date();

  private readonly dialogService = inject(DialogService);
  private readonly settlementsService = inject(SettlementsService);
  private readonly settlementCategoriesService = inject(SettlementCategoriesService);
  private readonly investmentService = inject(InvestmentService);
  private readonly confirmationService = inject(ConfirmationService);
  private readonly translateService = inject(TranslateService);
  private readonly sharedMessageService = inject(SharedMessageService);
  private readonly settlementSummaryService = inject(SettlementSummaryService);
  private readonly chartMapper = inject(SettlementChartMapper);
  private readonly investmentSummaryService = inject(InvestmentSummaryService);
  private readonly investmentChartMapper = inject(InvestmentChartMapper);

  readonly InvestmentType = InvestmentType;

  /** Categories by id, for the icons on the income and expense lists. */
  readonly settlementCategories = toSignal(
    this.settlementCategoriesService.getAllSettlementCategories().pipe(
      // waits for the translation file, which may still be loading when the page opens
      switchMap(categories => this.translateService.get('settlement.category').pipe(
        map(() => SettlementCategoryUtil.toOptions(categories, this.translateService)),
      )),
      map(options => new Map(options.map(option => [option.id, option]))),
      catchError(err => {
        // the lists work without the icons
        console.error(err);
        return of(new Map<string, SettlementCategoryOption>());
      }),
    ),
    { initialValue: new Map<string, SettlementCategoryOption>() },
  );

  // ----- Income / expense summaries ---------------------------------------------------------

  /** Month (yyyy-MM) chosen in the top date changer; drives the month summary cards. */
  private readonly selectedSummaryMonth$ = new BehaviorSubject<string>(DateUtil.toYearMonth(this.date));
  /** Year chosen in the date changer above the year chart; drives the income/expense year chart. */
  readonly selectedYearChartYear$ = new BehaviorSubject<number>(this.date.getFullYear());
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

  /** Entries of the selected chart year, for the categories below the income/expense year chart. */
  readonly yearSettlements$ = combineLatest([
    this.selectedYearChartYear$.pipe(distinctUntilChanged()),
    this.settlementSummaryRefresh$,
  ]).pipe(
    switchMap(([year]) => this.settlementsService.getSettlementsBetweenDates(new Date(year, 0), new Date(year, 11)).pipe(
      catchError(err => {
        console.error(err);
        this.sharedMessageService.showErrorMessage(
          new SharedMessage('global.messages.error', err?.error?.detail ?? 'global.messages.errorDetails'));
        return of([] as Settlement[]);
      }),
    )),
  );

  // ----- Investments -------------------------------------------------------------------------

  /** Emits after investments were added, changed, sold or deleted, so the list is fetched again. */
  private readonly investmentRefresh$ = new BehaviorSubject<void>(undefined);

  /**
   * Active investments valued today. The list does not depend on the selected month:
   * the app shows only the current state of investments (no history).
   */
  readonly investments = toSignal(
    this.investmentRefresh$.pipe(
      switchMap(() => this.investmentService.getActiveInvestments().pipe(
        catchError(err => {
          console.error(err);
          this.sharedMessageService.showErrorMessage(
            new SharedMessage('global.messages.error', err?.error?.detail ?? 'global.messages.errorDetails'));
          return of([] as Investment[]);
        }),
      )),
    ),
    { initialValue: [] as Investment[] },
  );

  /** Purchase and current value per type of the investments active today (shared by the charts below). */
  private readonly investmentTypes$ = this.investmentRefresh$.pipe(
    switchMap(() => this.investmentSummaryService.getByType().pipe(
      catchError(err => this.onInvestmentSummaryError<InvestmentTypeSummary>(err)))),
    shareReplay({ bufferSize: 1, refCount: true }),
  );

  /** Market positions active today, one request for the stock, crypto, gold and silver panels. */
  private readonly marketPositions$ = this.investmentRefresh$.pipe(
    switchMap(() => this.investmentSummaryService.getMarketPositions().pipe(
      catchError(err => this.onInvestmentSummaryError<MarketPositionSummary>(err)))),
    shareReplay({ bufferSize: 1, refCount: true }),
  );

  /** Doughnut with the current value of the portfolio per type. */
  readonly portfolioDoughnut$ = this.investmentTypes$.pipe(
    map(types => this.investmentChartMapper.toPortfolioDoughnut(types)),
  );

  readonly stockChart$ = this.positionsChart$(InvestmentType.STOCK);
  readonly cryptoChart$ = this.positionsChart$(InvestmentType.CRYPTO);
  readonly goldChart$ = this.positionsChart$(InvestmentType.GOLD);
  readonly silverChart$ = this.positionsChart$(InvestmentType.SILVER);
  readonly goldCards$ = this.marketPositions$.pipe(
    map(positions => this.investmentChartMapper.toProfitCards(positions, InvestmentType.GOLD)));
  readonly silverCards$ = this.marketPositions$.pipe(
    map(positions => this.investmentChartMapper.toProfitCards(positions, InvestmentType.SILVER)));

  /** Bonds and deposits of the chart year, one line per investment. */
  readonly interestChart$ = combineLatest([
    this.selectedYearChartYear$.pipe(distinctUntilChanged()),
    this.investmentRefresh$,
  ]).pipe(
    switchMap(([year]) => this.investmentSummaryService.getInterestMonthly(year).pipe(
      catchError(err => this.onInvestmentSummaryError<InterestInvestmentMonthly>(err)),
      map(items => this.investmentChartMapper.toInterestLines(items, year)),
    )),
  );

  ngOnInit(): void {
    this.onDateChange(this.date);
  }

  /** Top date changer: entries and summary cards of the month. The year chart is not affected. */
  onDateChange(date: Date): void {
    this.date = date;
    this.selectedSummaryMonth$.next(DateUtil.toYearMonth(date));
    this.loadSettlements();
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

  /** Fetches the investment list and the investment charts again. */
  refreshInvestments(): void {
    this.investmentRefresh$.next();
  }

  private positionsChart$(type: InvestmentType) {
    return this.marketPositions$.pipe(map(positions => this.investmentChartMapper.toMarketPositionsBar(positions, type)));
  }

  private onInvestmentSummaryError<T>(err: any): Observable<T[]> {
    console.error(err);
    this.sharedMessageService.showErrorMessage(
      new SharedMessage('global.messages.error', err?.error?.detail ?? 'global.messages.errorDetails'));
    return of([]);
  }

  openDialog(emitSettlementPreviewType: EmitSettlementPreviewType): void {
    switch (emitSettlementPreviewType.buttonClickType) {
      case 'refresh': {
        const investment = emitSettlementPreviewType?.settlement as Investment | undefined;
        if (investment) {
          this.onRefreshPriceClick([investment.id]);
        }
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
            this.deleteInvestment((emitSettlementPreviewType.settlement as Investment).id);
          },
          key: 'mainDialog'
        });
        break;
      }
      case 'add':
      case 'copy':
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
        this.openSoldInvestmentDialog(InvestmentType.STOCK);
        break;
      }
      case 'compare-years': {
        this.compareYears();
        break;
      }
    }
  }

  private openSoldInvestmentDialog(type: InvestmentType): void {
    this.dialogService.open(SoldInvestmentDialogComponent, {
      header: this.translateService.instant('global.header.soldStock'),
      data: {
        type,
        year: this.selectedYearChartYear$.value
      },
      closable: true,
      width: '70%',
      breakpoints: { '960px': '95vw' },
      focusOnShow: false
    });
  }

  private compareYears(savingType?: InvestmentType): void {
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

  deleteInvestment(id: string): void {
    this.investmentService.deleteInvestment(id).subscribe({
      next: () => {
        this.refreshInvestments();
      },
      error: (err) => {
        console.log(err);
        this.sharedMessageService.showErrorMessage(
          new SharedMessage('global.messages.error', err?.error?.detail ?? 'global.messages.errorDetails'));
      }
    });
  }

  onDialogResponse(res: any): void {
    if (res?.save) {
      this.loadSettlements();
      this.refreshSettlementSummaries();
    }
  }

  onSavingDialogResponse(res?: InvestmentDialogResult): void {
    this.settlementSavingComponent().selectedSettlement = undefined;
    if (res?.save) {
      this.refreshInvestments();
    }
    if (res?.sold) {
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
    this.investmentService.refreshLinkPrices(ids).subscribe({
      next: (res) => {
        if (res.failed.length > 0) {
          this.sharedMessageService.showErrorMessage(new SharedMessage('global.messages.error', 'investment.messages.refreshPriceFailed'));
        } else {
          this.sharedMessageService.showSuccessMessage(new SharedMessage('global.messages.success', 'settlement.messages.refreshPriceSuccess'));
        }
        if (res.refreshed.length > 0) {
          this.refreshInvestments();
        }
      },
      error: (err) => {
        this.sharedMessageService.showErrorMessage(new SharedMessage('global.messages.error', 'global.messages.errorDetails'));
      }
    })
  }

  private onUnrealizedProfitClick(): void {
    this.dialogService.open(UnrealizedProfitDialogComponent, {
      header: this.translateService.instant('global.header.unrealizedProfit'),
      closable: true,
      width: '50%',
      breakpoints: { '960px': '95vw' },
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
