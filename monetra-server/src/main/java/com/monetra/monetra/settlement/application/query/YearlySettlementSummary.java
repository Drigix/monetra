package com.monetra.monetra.settlement.application.query;

import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;

/**
 * Read model: incomes and expenses of one year in one currency.
 *
 * @param balance {@code income - expense}
 */
public record YearlySettlementSummary(
        int year,
        Currency currency,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal balance
) {

    /** Builds the summary from the totals; a year without entries has zero totals. */
    public static YearlySettlementSummary of(int year, Currency currency, BigDecimal income, BigDecimal expense) {
        return new YearlySettlementSummary(year, currency, income, expense, income.subtract(expense));
    }
}
