package com.monetra.monetra.investment.application.query;

import com.monetra.monetra.investment.domain.model.InvestmentType;

import java.math.BigDecimal;

/**
 * Sums of market investments of one position (one instrument, or one description when there is no instrument),
 * as returned by the grouped repository query. The current value is not rounded yet.
 *
 * @param instrumentCode null for investments without an instrument
 * @param label          description of the position
 */
public record MarketPositionTotals(InvestmentType type,
                                   String instrumentCode,
                                   String label,
                                   long count,
                                   BigDecimal purchaseValue,
                                   BigDecimal currentValue) {
}
