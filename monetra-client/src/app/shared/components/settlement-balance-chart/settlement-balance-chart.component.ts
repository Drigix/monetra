import {
  Component, EventEmitter,
  inject,
  Input,
  NgZone,
  OnChanges,
  Output,
  ViewChild
} from '@angular/core';
import { TranslateService } from "@ngx-translate/core";
import { Currency } from '@entities/enums/currency.enum';
import { SettlementType } from '@entities/enums/settlement-type.enum';
import { SettlementCategoryOption } from '@entities/settlement-category.model';
import { Settlement } from '@entities/settlement.model';
import { ButtonClickType } from '@entities/types/button-click.types';
import { BarLineData } from '@shared/charts/bar-chart.builder';
import { fadeColor, resolveCssColor } from '@shared/charts/chart-palette';
import { MoneyUtil } from '@shared/utils/money.util';
import { Chart, ChartDataset, ChartOptions, Plugin, TooltipItem } from 'chart.js';
import { UIChart } from 'primeng/chart';
import {
  CategoryShare
} from '../settlement-balance-category-list-view/settlement-balance-category-list-view.component';

/** Category picked on the list; the same category can have both incomes and expenses. */
interface SelectedCategory {
  type: SettlementType;
  share: CategoryShare;
}

/** Height of the plot in px, without the row of values under it. */
const PLOT_HEIGHT = 330;
/** Space for the names of the months between the incomes and the expenses, in px. */
const MONTHS_GAP = 32;
const MAX_TICKS = 5;
/** Narrower charts (phones) get smaller labels, so the months do not overlap. */
const NARROW_CHART = 500;

/**
 * Incomes (up) and expenses (down) of every month of the year, with the sums below. The sums open the list of
 * categories. A click on a category shows its part of every month, a click on a month limits the sums to it.
 */
@Component({
  selector: 'app-settlement-balance-chart',
  templateUrl: './settlement-balance-chart.component.html',
  styleUrls: ['./settlement-balance-chart.component.scss'],
  standalone: false
})
export class SettlementBalanceChartComponent implements OnChanges {

  @Input() data: BarLineData | null = null;
  @Input() year = new Date().getFullYear();
  @Input() settlements: Settlement[] = [];
  @Input() categories: Map<string, SettlementCategoryOption> = new Map();

  @Output() emitActionButtonClicked = new EventEmitter<ButtonClickType>();

  @ViewChild(UIChart) chart?: UIChart;

  readonly SettlementType = SettlementType;

  chartData: { labels: string[], datasets: ChartDataset<'bar', number[]>[] } = { labels: [], datasets: [] };
  options: ChartOptions<'bar'> = {};
  readonly plugins: Plugin[] = [{
    id: 'balanceMonths',
    beforeDatasetsDraw: chart => this.drawSelectedMonth(chart),
    afterDatasetsDraw: chart => this.drawMonthNames(chart)
  }];

  summarizePrizesLeft: number = 0;
  summarizePrizesRight: number = 0;
  balance: number = 0;

  settlementCategoryTypeClick: 'showSettlementIncomeCategories' | 'showSettlementExpenseCategories' | null = null;
  /** Entries summed on the open list of categories. */
  listedSettlements: Settlement[] = [];
  /** Index of the month the sums are limited to, null for the whole year. */
  selectedMonth: number | null = null;
  selectedCategory: SelectedCategory | null = null;

  private incomes: number[] = [];
  private expenses: number[] = [];
  /** Sums of the selected category per month. */
  private categoryAmounts: number[] = [];

  private readonly translateService = inject(TranslateService);
  private readonly zone = inject(NgZone);

  ngOnChanges(): void {
    this.incomes = this.datasetValues(0);
    this.expenses = this.datasetValues(1);
    this.refreshSums();
    this.refreshChart();
  }

  settlementCategoryClick(type: 'in' | 'out'): void {
    const clicked = type === 'in' ? 'showSettlementIncomeCategories' : 'showSettlementExpenseCategories';
    this.settlementCategoryTypeClick = this.settlementCategoryTypeClick === clicked ? null : clicked;
    this.refreshSums();
  }

  /** Shows the category on the chart; the second click on the same one brings all of them back. */
  onCategoryClick(share: CategoryShare): void {
    const type = this.listedType!;
    const isSelected = this.selectedCategory?.type === type
      && this.selectedCategory.share.categoryId === share.categoryId;
    this.selectedCategory = isSelected ? null : { type, share };
    this.refreshChart();
  }

  clearCategory(): void {
    this.selectedCategory = null;
    this.refreshChart();
  }

  /** Limits the sums and the list to the month; null brings the whole year back. */
  selectMonth(month: number | null): void {
    this.selectedMonth = this.selectedMonth === month ? null : month;
    this.refreshSums();
    this.chart?.chart?.update('none');
  }

  onActionButtonClicked(buttonClickType: ButtonClickType): void {
    this.emitActionButtonClicked.emit(buttonClickType);
  }

  formatAmount(value: number, signed = false): string {
    return MoneyUtil.format(value, Currency.PLN, signed);
  }

  /** Highlighted row of the list; undefined when the picked category is not on it. */
  get selectedCategoryId(): string | null | undefined {
    return this.selectedCategory?.type === this.listedType ? this.selectedCategory?.share.categoryId : undefined;
  }

  get selectedMonthName(): string {
    return this.selectedMonth === null ? '' : this.monthName(this.selectedMonth);
  }

  get categoryTotal(): number {
    return this.sum(this.categoryAmounts);
  }

  /** Monthly average, counting only the months that have any entries. */
  get categoryAverage(): number {
    const months = this.incomes.filter((income, i) => income > 0 || this.expenses[i] > 0).length;
    return months > 0 ? this.categoryTotal / months : 0;
  }

  /** Type of the entries on the open list, null when it is closed. */
  private get listedType(): SettlementType | null {
    switch (this.settlementCategoryTypeClick) {
      case 'showSettlementIncomeCategories': return SettlementType.IN;
      case 'showSettlementExpenseCategories': return SettlementType.OUT;
      default: return null;
    }
  }

  private refreshSums(): void {
    const month = this.selectedMonth;
    this.summarizePrizesLeft = month === null ? this.sum(this.incomes) : this.incomes[month] ?? 0;
    this.summarizePrizesRight = month === null ? this.sum(this.expenses) : this.expenses[month] ?? 0;
    this.balance = this.summarizePrizesLeft - this.summarizePrizesRight;
    this.listedSettlements = this.entriesOf(this.listedType)
      .filter(settlement => month === null || this.monthIndex(settlement) === month);
  }

  /** The chart counts only entries in PLN, so the categories do the same. */
  private entriesOf(type: SettlementType | null): Settlement[] {
    return this.settlements.filter(settlement =>
      settlement.type === type && (settlement.currency ?? Currency.PLN) === Currency.PLN);
  }

  private refreshChart(): void {
    const selected = this.selectedCategory;
    this.categoryAmounts = this.incomes.map(() => 0);
    if (selected) {
      this.entriesOf(selected.type)
        .filter(settlement => (settlement.categoryId ?? null) === selected.share.categoryId)
        .forEach(settlement => this.categoryAmounts[this.monthIndex(settlement)] += settlement.amount);
    }

    // a picked category gives its side the whole height, so its bars are easier to compare
    const sides = [
      { type: SettlementType.IN, axis: 'income', values: this.incomes, color: 'var(--p-teal-600)' },
      { type: SettlementType.OUT, axis: 'expense', values: this.expenses, color: 'var(--p-rose-600)' }
    ].filter(side => !selected || side.type === selected.type);

    this.chartData = {
      labels: this.data?.labels as string[] ?? [],
      datasets: sides.flatMap(side => selected
        ? [
          this.bar(selected.share.label, side.axis, this.categoryAmounts, resolveCssColor(selected.share.color)),
          this.bar(side.type, side.axis, side.values.map((value, i) => value - this.categoryAmounts[i]),
            fadeColor(resolveCssColor(side.color)))
        ]
        : [this.bar(side.type, side.axis, side.values, resolveCssColor(side.color))])
    };
    this.options = this.buildOptions(sides);
  }

  private bar(label: string, yAxisID: string, data: number[], backgroundColor: string): ChartDataset<'bar', number[]> {
    return {
      label, yAxisID, data, backgroundColor,
      stack: yAxisID,
      grouped: false,
      borderRadius: 4,
      maxBarThickness: 32,
      barPercentage: 0.6,
      categoryPercentage: 1
    };
  }

  private buildOptions(sides: { axis: string, values: number[] }[]): ChartOptions<'bar'> {
    const textColor = resolveCssColor('var(--uwb-text-subtle)');
    const maxima = sides.map(side => Math.max(...side.values, 0) || 1);
    const range = this.sum(maxima);
    // the same unit on both axes, so an income and an expense of the same amount have bars of the same height
    const gap = MONTHS_GAP / sides.length * range / (PLOT_HEIGHT - MONTHS_GAP);
    const step = this.tickStep(range);
    const scales: NonNullable<ChartOptions<'bar'>['scales']> = {
      x: {
        grid: { display: false },
        border: { display: false },
        ticks: {
          color: resolveCssColor('var(--uwb-text)'),
          font: context => ({ size: context.chart.width < NARROW_CHART ? 10 : 12 }),
          autoSkip: false,
          maxRotation: 0,
          callback: (_, index) => this.selectedCategory
            ? MoneyUtil.formatThousands(this.categoryAmounts[index])
            : MoneyUtil.formatThousands(this.incomes[index] - this.expenses[index], true)
        }
      }
    };
    sides.forEach((side, i) => scales[side.axis] = {
      position: 'left',
      stack: 'balance',
      // the heavier axis is placed on top
      weight: side.axis === 'income' ? 1 : 0,
      stackWeight: maxima[i] + gap,
      stacked: true,
      reverse: side.axis === 'expense',
      min: -gap,
      max: maxima[i],
      border: { display: false },
      grid: { color: 'rgba(255, 255, 255, 0.1)', drawTicks: false },
      ticks: { color: textColor, font: { size: 12 }, padding: 8, callback: value => this.tickLabel(Number(value)) },
      afterBuildTicks: axis => axis.ticks = Array.from(
        { length: Math.max(...side.values, 0) > 0 ? Math.floor(maxima[i] / step) : 0 }, (_, tick) => ({ value: (tick + 1) * step }))
    });

    return {
      maintainAspectRatio: false,
      animation: { duration: matchMedia('(prefers-reduced-motion: reduce)').matches ? 0 : 250 },
      interaction: { mode: 'index', intersect: false },
      onClick: (event, _, chart) => {
        const month = chart.scales['x'].getValueForPixel(event.x ?? -1);
        if (month !== undefined && month >= 0 && month < this.incomes.length) {
          // p-chart creates the chart outside of the Angular zone
          this.zone.run(() => this.selectMonth(month));
        }
      },
      onHover: (event, _, chart) => chart.canvas.style.cursor = event.type === 'mouseout' ? '' : 'pointer',
      plugins: {
        legend: { display: false },
        tooltip: {
          callbacks: {
            title: items => items.length > 0 ? `${this.monthName(items[0].dataIndex)} ${this.year}` : '',
            label: item => this.tooltipLabel(item),
            footer: items => items.length > 0 ? this.tooltipBalance(items[0].dataIndex) : ''
          }
        }
      },
      scales
    };
  }

  /** The faded part of a bar stands for the whole month, so its label shows the sum of the month. */
  private tooltipLabel(item: TooltipItem<'bar'>): string {
    const month = item.dataIndex;
    switch (item.dataset.label) {
      case SettlementType.IN:
        return ` ${this.translateService.instant('settlement.type.in')}: ${this.formatAmount(this.incomes[month])}`;
      case SettlementType.OUT:
        return ` ${this.translateService.instant('settlement.type.out')}: ${this.formatAmount(this.expenses[month])}`;
      default:
        return ` ${item.dataset.label}: ${this.formatAmount(this.categoryAmounts[month])}`;
    }
  }

  private tooltipBalance(month: number): string {
    const balance = this.formatAmount(this.incomes[month] - this.expenses[month], true);
    return `${this.translateService.instant('settlement.type.balance')}: ${balance}`;
  }

  private drawSelectedMonth(chart: Chart): void {
    if (this.selectedMonth === null) {
      return;
    }
    const { ctx, chartArea, scales } = chart;
    const width = chartArea.width / this.incomes.length;
    ctx.save();
    ctx.fillStyle = 'rgba(255, 255, 255, 0.1)';
    ctx.beginPath();
    ctx.roundRect(scales['x'].getPixelForValue(this.selectedMonth) - width / 2, chartArea.top,
      width, scales['x'].bottom - chartArea.top, 8);
    ctx.fill();
    ctx.restore();
  }

  private drawMonthNames(chart: Chart): void {
    const { ctx, scales } = chart;
    const y = scales['income'] && scales['expense']
      ? scales['income'].bottom
      : scales['income'] ? scales['income'].bottom - MONTHS_GAP / 2 : scales['expense'].top + MONTHS_GAP / 2;
    ctx.save();
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    const size = chart.width < NARROW_CHART ? 11 : 13;
    this.chartData.labels.forEach((label, month) => {
      const isSelected = this.selectedMonth === month;
      ctx.font = `${isSelected ? 700 : 500} ${size}px ${getComputedStyle(chart.canvas).fontFamily}`;
      ctx.fillStyle = resolveCssColor(
        isSelected || this.selectedMonth === null ? 'var(--uwb-text)' : 'var(--uwb-text-subtle)');
      ctx.fillText(label, scales['x'].getPixelForValue(month), y);
    });
    ctx.restore();
  }

  /** 1, 2 or 5 times a power of ten, so the ticks are round and there are only a few of them. */
  private tickStep(range: number): number {
    const magnitude = Math.pow(10, Math.floor(Math.log10(range / MAX_TICKS)));
    return [1, 2, 5, 10].map(factor => factor * magnitude).find(step => range / step <= MAX_TICKS)!;
  }

  private tickLabel(value: number): string {
    return value >= 1000 ? this.translateService.instant('settlement.balanceChart.thousands', { value: value / 1000 }) : `${value}`;
  }

  private monthName(month: number): string {
    const name = new Date(this.year, month, 1).toLocaleString('pl-PL', { month: 'long' });
    return name.charAt(0).toUpperCase() + name.slice(1);
  }

  private monthIndex(settlement: Settlement): number {
    return Number(settlement.period.split('-')[1]) - 1;
  }

  private datasetValues(index: number): number[] {
    return this.data?.datasets?.[index]?.data.map(value => Number(value)) ?? [];
  }

  private sum(values: number[]): number {
    return values.reduce((sum, value) => sum + value, 0);
  }
}
