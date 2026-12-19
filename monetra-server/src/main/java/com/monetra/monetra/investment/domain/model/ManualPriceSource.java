package com.monetra.monetra.investment.domain.model;

/**
 * Price is typed in by the user.
 */
public record ManualPriceSource() implements PriceSource {

    private static final ManualPriceSource INSTANCE = new ManualPriceSource();

    public static ManualPriceSource instance() {
        return INSTANCE;
    }

    @Override
    public PriceSourceKind kind() {
        return PriceSourceKind.MANUAL;
    }
}
