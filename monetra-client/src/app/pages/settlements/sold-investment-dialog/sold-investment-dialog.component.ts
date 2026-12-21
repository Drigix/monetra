import { Component, inject, OnInit } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { DynamicDialogConfig } from 'primeng/dynamicdialog';
import { Currency } from '@entities/enums/currency.enum';
import { InvestmentType } from '@entities/enums/investment-type.enum';
import { InvestmentSale } from '@entities/investment-sale.model';
import { InvestmentSaleService } from '@services/investment-sale.service';
import { BarChartBuilder, BarLineData } from '@shared/charts/bar-chart.builder';
import { monthLabel } from '@shared/charts/chart-labels';
import { readChartPalette } from '@shared/charts/chart-palette';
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
    this.investmentSaleService.getSalesOfYear(date.getFullYear()).subscribe({
      next: (res) => {
        this.sales = this.type ? res.filter(s => s.type === this.type) : res;
        this.chartData = this.buildChart(this.sales, date.getFullYear());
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

  /** Purchase and sale values of the sales of each month (by sale date). */
  private buildChart(sales: InvestmentSale[], year: number): BarLineData {
    const purchaseValues = new Array(12).fill(0);
    const saleValues = new Array(12).fill(0);
    for (const sale of sales) {
      const month = this.toDate(sale.saleDate).getMonth();
      purchaseValues[month] += sale.purchaseValue;
      saleValues[month] += sale.saleValue;
    }
    const labels = purchaseValues.map((_, month) => monthLabel(DateUtil.toYearMonth(new Date(year, month, 1))));
    const palette = readChartPalette();
    return BarChartBuilder.create()
      .labels(labels)
      .bar(this.translateService.instant('investment.purchaseValue'), purchaseValues, palette.saving)
      .bar(this.translateService.instant('investment.saleValue'), saleValues, palette.income)
      .build();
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
