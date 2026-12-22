package com.monetra.monetra.investment.application.query;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Rounding shared by the chart summaries: amounts with scale 2, profit in percent with scale 2.
 */
final class SummaryAmounts {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private SummaryAmounts() {
    }

    /** Amount with scale 2; zero when the query returned no value. */
    static BigDecimal amount(BigDecimal value) {
        return (value != null ? value : BigDecimal.ZERO).setScale(2, RoundingMode.HALF_EVEN);
    }

    /** Profit relative to the purchase value in percent, zero when the purchase value is zero. */
    static BigDecimal percent(BigDecimal profit, BigDecimal purchaseValue) {
        if (purchaseValue.signum() == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return profit.multiply(HUNDRED).divide(purchaseValue, 2, RoundingMode.HALF_EVEN);
    }
}
