import { Currency } from "../enums/currency.enum";

// entities/settlement-summary.model.ts
export interface MonthlySettlementSummary {
    period: string;        // yyyy-MM
    currency: Currency;
    income: number;
    expense: number;
    balance: number;
}

export interface YearlySettlementSummary {
    year: number;
    currency: Currency;
    income: number;
    expense: number;
    balance: number;
}