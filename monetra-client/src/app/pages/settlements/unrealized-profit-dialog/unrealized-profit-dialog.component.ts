import { Component, inject, OnInit } from '@angular/core';
import { DynamicDialogConfig } from 'primeng/dynamicdialog';
import { Investment } from '@entities/investment.model';
import { UnrealizedProfitItem, UnrealizedProfitTotal } from '@entities/unrealized-profit-dialog.model';
import { InvestmentSummaryUtil } from '@shared/utils/investment-summary.util';
import { investmentTypeLabelKey } from 'src/app/models/constans/investment-type.const';

@Component({
  selector: 'unrealized-profit-dialog',
  templateUrl: 'unrealized-profit-dialog.component.html',
  standalone: false
})
export class UnrealizedProfitDialogComponent implements OnInit {

  readonly typeLabelKey = investmentTypeLabelKey;

  items: UnrealizedProfitItem[] = [];
  totals: UnrealizedProfitTotal[] = [];

  private readonly config = inject(DynamicDialogConfig);

  ngOnInit(): void {
    const investments: Investment[] = this.config.data?.investments ?? [];
    this.items = InvestmentSummaryUtil.sumByType(investments);
    this.totals = InvestmentSummaryUtil.sumByCurrency(this.items);
  }
}
