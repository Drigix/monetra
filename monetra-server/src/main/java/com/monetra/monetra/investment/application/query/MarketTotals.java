package com.monetra.monetra.investment.application.query;

import com.monetra.monetra.investment.domain.model.InvestmentType;

import java.math.BigDecimal;

/**
 * Sums of market and cash investments of one type, as returned by the grouped repository query.
 * The current value is not rounded yet.
 */
public record MarketTotals(InvestmentType type,
                           long count,
                           BigDecimal purchaseValue,
                           BigDecimal currentValue) {
}
