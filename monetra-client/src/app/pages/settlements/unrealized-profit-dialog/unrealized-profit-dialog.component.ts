import { Component, DestroyRef, inject, OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { UnrealizedProfitItem, UnrealizedProfitTotal } from '@entities/unrealized-profit-dialog.model';
import { SharedMessage } from '@entities/shared-message.model';
import { InvestmentSummaryService } from '@services/investment-summary.service';
import { SharedMessageService } from '@services/shared-message.service';
import { InvestmentChartMapper } from '@shared/charts/mapper/investment-chart.mapper';
import { InvestmentSummaryUtil } from '@shared/utils/investment-summary.util';
import { investmentTypeLabelKey } from 'src/app/models/constans/investment-type.const';

/** Purchase value, current value and profit of the active investments per type (server: /investment-summary/by-type). */
@Component({
  selector: 'unrealized-profit-dialog',
  templateUrl: 'unrealized-profit-dialog.component.html',
  standalone: false
})
export class UnrealizedProfitDialogComponent implements OnInit {

  readonly typeLabelKey = investmentTypeLabelKey;

  items: UnrealizedProfitItem[] = [];
  totals: UnrealizedProfitTotal[] = [];

  private readonly summaryService = inject(InvestmentSummaryService);
  private readonly chartMapper = inject(InvestmentChartMapper);
  private readonly sharedMessageService = inject(SharedMessageService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.summaryService.getByType()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: types => {
          this.items = this.chartMapper.toUnrealizedProfit(types);
          this.totals = InvestmentSummaryUtil.sumByCurrency(this.items);
        },
        error: err => this.sharedMessageService.showErrorMessage(
          new SharedMessage('global.messages.error', err?.error?.detail ?? 'global.messages.errorDetails')),
      });
  }
}
