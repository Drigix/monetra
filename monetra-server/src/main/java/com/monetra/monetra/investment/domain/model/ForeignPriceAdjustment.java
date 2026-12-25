package com.monetra.monetra.investment.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Fixed correction of the value of market investments whose price currency differs from the investment
 * currency (e.g. a US stock bought for PLN). It approximates the exchange rate change since the purchase
 * with one percentage for all such investments, instead of real exchange rates.
 *
 * @param percent e.g. {@code 10} for +10%, may be negative
 */
public record ForeignPriceAdjustment(BigDecimal percent) {

    public static final ForeignPriceAdjustment NONE = new ForeignPriceAdjustment(BigDecimal.ZERO);

    public ForeignPriceAdjustment {
        Objects.requireNonNull(percent, "percent");
    }

    /** Multiplier of the value, e.g. {@code 1.10} for 10%. */
    public BigDecimal factor() {
        return BigDecimal.ONE.add(percent.movePointLeft(2));
    }
}
