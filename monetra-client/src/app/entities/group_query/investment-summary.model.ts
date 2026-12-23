import { Currency } from "@entities/enums/currency.enum";
import { InvestmentType } from "@entities/enums/investment-type.enum";

/** Purchase and current value of the active investments of one type (server: InvestmentTypeSummaryResponse). */
export interface InvestmentTypeSummary {
    type: InvestmentType;
    currency: Currency;
    count: number;
    purchaseValue: number;
    currentValue: number;
    profit: number;
    /** profit in percent of the purchase value, e.g. 12.50 */
    profitPercent: number;
}

/** One position of market investments: one instrument, or one description without an instrument. */
export interface MarketPositionSummary {
    type: InvestmentType;
    /** null for investments without an instrument */
    instrumentCode: string | null;
    label: string;
    currency: Currency;
    count: number;
    purchaseValue: number;
    currentValue: number;
    profit: number;
    profitPercent: number;
}

/** Value of one bond or deposit at the end of every month of a year. */
export interface InterestInvestmentMonthly {
    investmentId: string;
    type: InvestmentType;
    description: string;
    currency: Currency;
    purchaseValue: number;
    /** yyyy-MM-dd */
    purchaseDate: string;
    /** yyyy-MM-dd */
    maturityDate: string;
    /** always 12 entries */
    values: MonthValue[];
}

export interface MonthValue {
    /** yyyy-MM */
    period: string;
    /** null for months before the purchase or after the maturity */
    value: number | null;
}

/** Sums of the sales of one month (server: MonthlyInvestmentSaleSummaryResponse). */
export interface MonthlyInvestmentSaleSummary {
    /** yyyy-MM */
    period: string;
    currency: Currency;
    count: number;
    purchaseValue: number;
    saleValue: number;
    profit: number;
}
