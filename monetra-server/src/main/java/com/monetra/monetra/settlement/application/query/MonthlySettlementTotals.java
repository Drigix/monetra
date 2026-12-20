package com.monetra.monetra.settlement.application.query;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Sums of incomes and expenses of one month, as returned by the grouped repository query.
 * Only months that have entries are returned.
 */
public record MonthlySettlementTotals(YearMonth period, BigDecimal income, BigDecimal expense) {
}
