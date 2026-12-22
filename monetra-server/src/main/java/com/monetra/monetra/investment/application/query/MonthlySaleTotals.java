package com.monetra.monetra.investment.application.query;

import java.math.BigDecimal;

/**
 * Sums of the sales of one month, as returned by the grouped repository query.
 * Only months that have sales are returned.
 *
 * @param month month of the sale date, 1 to 12
 */
public record MonthlySaleTotals(int month,
                                long count,
                                BigDecimal purchaseValue,
                                BigDecimal saleValue) {
}
