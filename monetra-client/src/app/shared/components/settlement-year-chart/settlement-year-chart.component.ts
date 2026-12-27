import {
  Component, EventEmitter,
  Input,
  OnChanges,
  OnInit, Output,
  SimpleChanges
} from '@angular/core';
import { TranslateService } from "@ngx-translate/core";
import { ButtonClickType } from '@entities/types/button-click.types';
import { BarLineData } from '@shared/charts/bar-chart.builder';
import { MoneyUtil } from '@shared/utils/money.util';

/** Sum of one series of the chart, e.g. the purchase value of all positions. */
interface SeriesSum {
  label: string;
  color: string;
  value: string;
}

@Component({
  selector: 'app-settlement-year-chart',
  templateUrl: './settlement-year-chart.component.html',
  styleUrls: ['./settlement-year-chart.component.scss'],
  standalone: false
})
export class SettlementYearChartComponent implements OnInit, OnChanges {

  @Input() set data(data: BarLineData) {
    if (data?.datasets && Array.isArray(data.datasets)) {
      data.datasets.forEach((dataset: any) => {
        dataset.label = this.translateService.instant(dataset.label);
      });
    }
    this._data = data;
  };

  get data() {
    return this._data;
  }

  @Input() showSoldInvestmentButton = false;

  @Output() emitSoldInvestment = new EventEmitter();

  options: any;
  documentStyle: any;
  sums: SeriesSum[] = [];

  private _data: BarLineData = { labels: [], datasets: [] };

  constructor(
    private translateService: TranslateService
  ) {
  }

  ngOnInit(): void {
    this.documentStyle = getComputedStyle(document.documentElement);
    const textColor = this.documentStyle.getPropertyValue('--uwb-text-subtle');
    const textColorSecondary = this.documentStyle.getPropertyValue(
      '--text-color-secondary'
    );
    const surfaceBorder =
      this.documentStyle.getPropertyValue('--surface-border');

    this.options = {
      maintainAspectRatio: false,
      aspectRatio: 0.8,
      plugins: {
        legend: {
          labels: {
            color: textColor,
          },
        },
      },
      scales: {
        x: {
          ticks: {
            color: textColorSecondary,
            font: {
              weight: 500,
            },
          },
          grid: {
            color: surfaceBorder,
            drawBorder: false,
          },
        },
        y: {
          ticks: {
            color: textColorSecondary,
          },
          grid: {
            color: surfaceBorder,
            drawBorder: false,
          },
        },
      },
    };
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['data']) {
      // the label and the color come from the series, so they always match its bars
      this.sums = this.data?.datasets?.map(dataset => ({
        label: dataset.label ?? '',
        color: dataset.backgroundColor as string,
        value: MoneyUtil.format(dataset.data.reduce<number>((sum, value) => sum + Number(value), 0))
      })) ?? [];
    }
  }

  onActionButtonClicked(buttonClickType: ButtonClickType): void {
    this.emitSoldInvestment.emit(buttonClickType);
  }
}
