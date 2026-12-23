import { InvestmentType } from "@entities/enums/investment-type.enum";

export interface SeriesStyle {
    color: string;
    borderColor?: string;
}

export interface ChartPalette {
    income: SeriesStyle;
    expense: SeriesStyle;
    balance: SeriesStyle;
    saving: SeriesStyle;
}

/** Colors come from the theme CSS variables, so charts follow the theme. */
export function readChartPalette(): ChartPalette {
    const css = getComputedStyle(document.documentElement);
    const v = (name: string) => css.getPropertyValue(name).trim();
    return {
        income: { color: v('--uwb-price-in-color') },
        expense: { color: v('--uwb-price-out-color') },
        balance: { color: v('--uwb-info') },
        saving: { color: v('--uwb-price-save-color') },
    };
}

/** Fallback colors of investment types, used when the theme does not define --uwb-investment-<type>. */
const INVESTMENT_TYPE_COLORS: Record<InvestmentType, string> = {
    [InvestmentType.STOCK]: '#3b82f6',
    [InvestmentType.CRYPTO]: '#a855f7',
    [InvestmentType.GOLD]: '#eab308',
    [InvestmentType.SILVER]: '#94a3b8',
    [InvestmentType.BONDS]: '#22c55e',
    [InvestmentType.DEPOSIT]: '#14b8a6',
    [InvestmentType.NONE]: '#64748b',
};

/** Color of an investment type, the same on every chart. */
export function investmentTypeColor(type: InvestmentType): string {
    const css = getComputedStyle(document.documentElement);
    return css.getPropertyValue(`--uwb-investment-${type.toLowerCase()}`).trim() || INVESTMENT_TYPE_COLORS[type];
}
