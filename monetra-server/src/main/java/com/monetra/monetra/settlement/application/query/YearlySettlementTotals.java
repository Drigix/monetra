package com.monetra.monetra.settlement.application.query;

import java.math.BigDecimal;

/**
 * Sums of incomes and expenses of one year, as returned by the grouped repository query.
 * Only years that have entries are returned.
 */
public record YearlySettlementTotals(int year, BigDecimal income, BigDecimal expense) {
}
