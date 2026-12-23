import { inject, Injectable } from "@angular/core";
import { MonthlySettlementSummary, YearlySettlementSummary } from "@entities/group_query/settlement-summary.model";
import { BarChartBuilder, BarLineData } from "../bar-chart.builder";
import { readChartPalette } from "../chart-palette";
import { monthLabel } from "../chart-labels";
import { SummarizeSettlement } from "@entities/group_query/summarize-settlement.model";
import { TranslateService } from "@ngx-translate/core";

@Injectable({ providedIn: 'root' })
export class SettlementChartMapper {
    private readonly translateService = inject(TranslateService);

    /** Incomes and expenses for each month of the year (bar chart). */
    toYearBar(months: MonthlySettlementSummary[]): BarLineData {
        const p = readChartPalette();
        return BarChartBuilder.create()
            .labels(months.map(m => monthLabel(m.period)))
            .bar(this.t('settlement.type.in'), months.map(m => m.income), p.income)
            .bar(this.t('settlement.type.out'), months.map(m => m.expense), p.expense)
            .build();
    }

    /** Year-over-year comparison: incomes and expenses as bars, balance as a line. */
    toCompareYears(years: YearlySettlementSummary[]): BarLineData {
        const p = readChartPalette();
        return BarChartBuilder.create()
            .labels(years.map(y => String(y.year)))
            .bar(this.t('settlement.type.in'), years.map(y => y.income), p.income)
            .bar(this.t('settlement.type.out'), years.map(y => y.expense), p.expense)
            .line(this.t('settlement.type.balance'), years.map(y => y.balance), p.balance)
            .build();
    }

    /** Cards for the selected month: income, expense, balance. */
    toMonthSummary(months: MonthlySettlementSummary[], period: string): SummarizeSettlement[] {
        const m = months.find(x => x.period === period);
        if (!m) {
            return [];
        }
        const p = readChartPalette();
        const share = (value: number) => (m.income > 0 ? Math.round((value / m.income) * 100) : 0);
        return [
            new SummarizeSettlement('settlement.type.in', p.income.color, 100, m.income, 'pi pi-plus', 'in'),
            new SummarizeSettlement('settlement.type.out', p.expense.color, share(m.expense), m.expense, 'pi pi-minus', 'out'),
            new SummarizeSettlement('settlement.type.balance', p.balance.color, share(m.balance), m.balance, 'pi pi-wallet', 'save'),
        ];
    }

    private t(key: string): string {
        return this.translateService.instant(key);
    }
}