package com.monetra.monetra.investment.domain.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Type of an investment. It is set on creation and never changes, and it decides how the investment
 * is valued, where its price may come from and whether it can be sold.
 */
public enum InvestmentType {
    STOCK(ValuationKind.MARKET, EnumSet.of(PriceSourceKind.INSTRUMENT, PriceSourceKind.MANUAL)),
    CRYPTO(ValuationKind.MARKET, EnumSet.of(PriceSourceKind.INSTRUMENT, PriceSourceKind.MANUAL)),
    GOLD(ValuationKind.MARKET, EnumSet.allOf(PriceSourceKind.class)),
    SILVER(ValuationKind.MARKET, EnumSet.allOf(PriceSourceKind.class)),
    BONDS(ValuationKind.INTEREST, EnumSet.noneOf(PriceSourceKind.class)),
    DEPOSIT(ValuationKind.INTEREST, EnumSet.noneOf(PriceSourceKind.class)),
    /** Cash kept aside, no return. */
    NONE(ValuationKind.NOMINAL, EnumSet.noneOf(PriceSourceKind.class));

    private final ValuationKind valuationKind;
    private final Set<PriceSourceKind> allowedPriceSources;

    InvestmentType(ValuationKind valuationKind, Set<PriceSourceKind> allowedPriceSources) {
        this.valuationKind = valuationKind;
        this.allowedPriceSources = allowedPriceSources;
    }

    public ValuationKind valuationKind() {
        return valuationKind;
    }

    public boolean allowsPriceSource(PriceSourceKind kind) {
        return allowedPriceSources.contains(kind);
    }

    /**
     * Only market-valued investments can be sold. Fixed-term ones (bonds, deposits) run until maturity
     * and cash is simply changed or removed.
     */
    public boolean isSellable() {
        return valuationKind == ValuationKind.MARKET;
    }
}
