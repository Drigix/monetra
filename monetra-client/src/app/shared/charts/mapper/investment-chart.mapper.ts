import { inject, Injectable } from "@angular/core";
import { TranslateService } from "@ngx-translate/core";
import { InvestmentType } from "@entities/enums/investment-type.enum";
import {
    InterestInvestmentMonthly,
    InvestmentTypeSummary,
    MarketPositionSummary,
    MonthlyInvestmentSaleSummary
} from "@entities/group_query/investment-summary.model";
import { SummarizeSettlement } from "@entities/group_query/summarize-settlement.model";
import { UnrealizedProfitItem } from "@entities/unrealized-profit-dialog.model";
import { DateUtil } from "@shared/date/date.util";
import { investmentTypeLabelKey } from "src/app/models/constans/investment-type.const";
import { BarChartBuilder, BarLineData } from "../bar-chart.builder";
import { monthLabel } from "../chart-labels";
import { investmentTypeColor, readChartPalette } from "../chart-palette";
import { DoughnutChartBuilder, DoughnutData } from "../doughnut-chart.builder";

/** Bonds and deposits chart with the sums shown under it. */
export interface InterestChart {
    chart: BarLineData;
    purchaseTotal: number;
    currentTotal: number;
}

/** Colors of the lines of single bonds and deposits, repeated when there are more lines. */
const LINE_COLORS = ['#22c55e', '#14b8a6', '#3b82f6', '#f97316', '#a855f7', '#ec4899', '#eab308', '#64748b'];

/** Maps the investment summaries from the server to chart data. */
@Injectable({ providedIn: 'root' })
export class InvestmentChartMapper {
    private readonly translateService = inject(TranslateService);

    /** Current value of the portfolio per investment type. */
    toPortfolioDoughnut(types: InvestmentTypeSummary[]): DoughnutData {
        const withValue = types.filter(t => t.currentValue > 0);
        return DoughnutChartBuilder.create()
            .labels(withValue.map(t => this.typeLabel(t.type)))
            .dataset(this.t('investment.currentValue'),
                withValue.map(t => t.currentValue),
                withValue.map(t => investmentTypeColor(t.type)))
            .build();
    }

    /** Purchase and current value of every position of one market type. */
    toMarketPositionsBar(positions: MarketPositionSummary[], type: InvestmentType): BarLineData {
        const p = readChartPalette();
        const ofType = positions.filter(position => position.type === type);
        return BarChartBuilder.create()
            .labels(ofType.map(position => position.label))
            .bar(this.t('investment.purchaseValue'), ofType.map(position => position.purchaseValue), p.saving)
            .bar(this.t('investment.currentValue'), ofType.map(position => position.currentValue), p.income)
            .build();
    }

    /** Cards with the purchase value, current value and profit of one market type. */
    toProfitCards(positions: MarketPositionSummary[], type: InvestmentType): SummarizeSettlement[] {
        const ofType = positions.filter(position => position.type === type);
        if (ofType.length === 0) {
            return [];
        }
        const p = readChartPalette();
        const purchase = ofType.reduce((sum, position) => sum + position.purchaseValue, 0);
        const current = ofType.reduce((sum, position) => sum + position.currentValue, 0);
        const profit = current - purchase;
        const profitPercent = purchase > 0 ? Math.round(profit / purchase * 100) : 0;
        return [
            new SummarizeSettlement('investment.purchaseValue', p.saving.color, 0, purchase, 'pi pi-wallet', 'out'),
            new SummarizeSettlement('investment.currentValue', p.income.color, 0, current, 'pi pi-chart-line', 'in'),
            new SummarizeSettlement('investment.profit', p.balance.color, Math.abs(profitPercent), profit, 'pi pi-percentage', 'save'),
        ];
    }

    /**
     * One line per bond or deposit with its value at the end of every month of the year.
     * The current total is the value in the current month (for past years at the end of the year).
     */
    toInterestLines(items: InterestInvestmentMonthly[], year: number): InterestChart {
        const months = Array.from({ length: 12 }, (_, i) => DateUtil.toYearMonth(new Date(year, i, 1)));
        const today = new Date();
        const lastMonthIndex = year === today.getFullYear() ? today.getMonth() : 11;

        const builder = BarChartBuilder.create().labels(months.map(month => monthLabel(month)));
        let purchaseTotal = 0;
        let currentTotal = 0;
        items.forEach((item, index) => {
            const color = LINE_COLORS[index % LINE_COLORS.length];
            const values = item.values.map(v => v.value);
            builder.line(item.description, values, { color }, { spanGaps: false });
            purchaseTotal += item.purchaseValue;
            currentTotal += InvestmentChartMapper.lastValue(values, lastMonthIndex);
        });
        return { chart: builder.build(), purchaseTotal, currentTotal };
    }

    /** Purchase and sale value of the sales of every month. */
    toSalesMonthlyBar(months: MonthlyInvestmentSaleSummary[]): BarLineData {
        const p = readChartPalette();
        return BarChartBuilder.create()
            .labels(months.map(m => monthLabel(m.period)))
            .bar(this.t('investment.purchaseValue'), months.map(m => m.purchaseValue), p.saving)
            .bar(this.t('investment.saleValue'), months.map(m => m.saleValue), p.income)
            .build();
    }

    /** Rows of the unrealized profit dialog. */
    toUnrealizedProfit(types: InvestmentTypeSummary[]): UnrealizedProfitItem[] {
        return types.map(t => ({
            type: t.type,
            currency: t.currency,
            purchaseValue: t.purchaseValue,
            currentValue: t.currentValue,
            profit: t.profit,
            profitPercent: t.profitPercent,
        }));
    }

    /** Last value that is not null up to the given month; zero when there is none. */
    private static lastValue(values: (number | null)[], lastIndex: number): number {
        for (let i = Math.min(lastIndex, values.length - 1); i >= 0; i--) {
            if (values[i] !== null) {
                return values[i]!;
            }
        }
        return 0;
    }

    private typeLabel(type: InvestmentType): string {
        return this.t(investmentTypeLabelKey(type));
    }

    private t(key: string): string {
        return this.translateService.instant(key);
    }
}
