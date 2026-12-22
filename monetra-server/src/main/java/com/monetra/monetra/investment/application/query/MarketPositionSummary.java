package com.monetra.monetra.investment.application.query;

import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;

/**
 * Read model: one position of market investments (one instrument, or one description when there is no instrument).
 *
 * @param instrumentCode null for investments without an instrument
 * @param label          description of the position
 * @param profit         {@code currentValue - purchaseValue}
 * @param profitPercent  profit in percent of the purchase value, e.g. {@code 12.50}
 */
public record MarketPositionSummary(InvestmentType type,
                                    String instrumentCode,
                                    String label,
                                    Currency currency,
                                    long count,
                                    BigDecimal purchaseValue,
                                    BigDecimal currentValue,
                                    BigDecimal profit,
                                    BigDecimal profitPercent) {

    /** Rounds the sums of the position and calculates the profit. */
    public static MarketPositionSummary of(MarketPositionTotals totals, Currency currency) {
        BigDecimal purchase = SummaryAmounts.amount(totals.purchaseValue());
        BigDecimal current = SummaryAmounts.amount(totals.currentValue());
        BigDecimal profit = current.subtract(purchase);
        return new MarketPositionSummary(totals.type(), totals.instrumentCode(), totals.label(), currency,
                totals.count(), purchase, current, profit, SummaryAmounts.percent(profit, purchase));
    }
}
