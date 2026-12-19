package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.shared.domain.model.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Value of an investment on a given day: what was paid, what it is worth and the unrealized result.
 */
public record InvestmentValue(LocalDate valuedAt, Money purchaseValue, Money currentValue) {

    public InvestmentValue {
        Objects.requireNonNull(valuedAt, "valuedAt");
        Objects.requireNonNull(purchaseValue, "purchaseValue");
        Objects.requireNonNull(currentValue, "currentValue");
    }

    /**
     * Unrealized profit (positive) or loss (negative).
     */
    public Money profit() {
        return currentValue.minus(purchaseValue);
    }

    /**
     * Profit relative to the purchase value, in percent with scale 2, e.g. {@code 12.50}.
     * Zero when the purchase value is zero.
     */
    public BigDecimal profitPercent() {
        if (purchaseValue.isZero()) {
            return BigDecimal.ZERO.setScale(2);
        }
        return profit().amount()
                .multiply(BigDecimal.valueOf(100))
                .divide(purchaseValue.amount(), 2, RoundingMode.HALF_EVEN);
    }
}
