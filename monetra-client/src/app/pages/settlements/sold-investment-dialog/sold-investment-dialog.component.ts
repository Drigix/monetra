import { Component, inject, OnInit } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { DynamicDialogConfig } from 'primeng/dynamicdialog';
import { Currency } from '@entities/enums/currency.enum';
import { InvestmentType } from '@entities/enums/investment-type.enum';
import { InvestmentSale } from '@entities/investment-sale.model';
import { InvestmentSaleService } from '@services/investment-sale.service';
import { InvestmentSummaryService } from '@services/investment-summary.service';
import { BarLineData } from '@shared/charts/bar-chart.builder';
import { InvestmentChartMapper } from '@shared/charts/mapper/investment-chart.mapper';
import { forkJoin } from 'rxjs';
import { DateUtil } from '@shared/date/date.util';
import { investmentTypeLabelKey } from 'src/app/models/constans/investment-type.const';

type SoldInvestmentView = 'chart' | 'table';

@Component({
  selector: 'sold-investment-dialog',
  templateUrl: 'sold-investment-dialog.component.html',
  styleUrls: ['sold-investment-dialog.component.scss'],
  standalone: false
})
export class SoldInvestmentDialogComponent implements OnInit {

  readonly typeLabelKey = investmentTypeLabelKey;

  view: SoldInvestmentView = 'chart';
  viewOptions: { label: string; value: SoldInvestmentView; icon: string }[] = [];

  sales: InvestmentSale[] = [];
  chartData?: BarLineData;
  profitSums: { currency: Currency; sum: number }[] = [];
  type?: InvestmentType;
  date = new Date();
  loading = false;

  private readonly config = inject(DynamicDialogConfig);
  private readonly investmentSaleService = inject(InvestmentSaleService);
  private readonly investmentSummaryService = inject(InvestmentSummaryService);
  private readonly chartMapper = inject(InvestmentChartMapper);
  private readonly translateService = inject(TranslateService);

  ngOnInit(): void {
    this.viewOptions = [
      { label: this.translateService.instant('investment.views.chart'), value: 'chart', icon: 'pi pi-chart-bar' },
      { label: this.translateService.instant('investment.views.table'), value: 'table', icon: 'pi pi-table' }
    ];
    this.type = this.config.data?.type;
    const year: number = this.config.data?.year ?? new Date().getFullYear();
    this.loadSales(new Date(year, 0, 1));
  }

  loadSales(date: Date): void {
    this.date = date;
    this.loading = true;
    const year = date.getFullYear();
    forkJoin({
      sales: this.investmentSaleService.getSalesOfYear(year),
      months: this.investmentSummaryService.getSalesMonthly(year, this.type),
    }).subscribe({
      next: ({ sales, months }) => {
        this.sales = this.type ? sales.filter(s => s.type === this.type) : sales;
        this.chartData = this.chartMapper.toSalesMonthlyBar(months);
        this.profitSums = this.sumProfitByCurrency(this.sales);
        this.loading = false;
      },
      error: (err) => {
        console.error(err);
        this.loading = false;
      }
    });
  }

  toDate(isoDate: string): Date {
    return DateUtil.fromIsoDate(isoDate);
  }

  goToLink(linkUrl: string): void {
    window.open(linkUrl, '_blank');
  }

  private sumProfitByCurrency(sales: InvestmentSale[]): { currency: Currency; sum: number }[] {
    const sums: { currency: Currency; sum: number }[] = [];
    for (const sale of sales) {
      const existing = sums.find(s => s.currency === sale.currency);
      if (existing) {
        existing.sum += sale.profit;
      } else {
        sums.push({ currency: sale.currency, sum: sale.profit });
      }
    }
    return sums;
  }
}
