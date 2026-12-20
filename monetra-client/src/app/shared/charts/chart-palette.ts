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