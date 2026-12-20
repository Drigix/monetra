package com.monetra.monetra.settlement.application.query;

import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Read model: incomes and expenses of one month in one currency.
 *
 * @param balance {@code income - expense}
 */
public record MonthlySettlementSummary(
        YearMonth period,
        Currency currency,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal balance
) {

    /** Builds the summary from the totals; a month without entries has zero totals. */
    public static MonthlySettlementSummary of(YearMonth period, Currency currency, BigDecimal income, BigDecimal expense) {
        return new MonthlySettlementSummary(period, currency, income, expense, income.subtract(expense));
    }
}
