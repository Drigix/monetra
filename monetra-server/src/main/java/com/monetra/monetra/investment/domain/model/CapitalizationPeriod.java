package com.monetra.monetra.investment.domain.model;

import java.util.OptionalInt;

/**
 * How often interest is added to the principal (and then earns interest itself).
 * {@link #AT_MATURITY} adds all interest once, on the maturity date.
 */
public enum CapitalizationPeriod {
    MONTHLY(1),
    QUARTERLY(3),
    SEMI_ANNUAL(6),
    ANNUAL(12),
    AT_MATURITY(0);

    private final int months;

    CapitalizationPeriod(int months) {
        this.months = months;
    }

    /**
     * Length of one period in months, empty for {@link #AT_MATURITY}.
     */
    public OptionalInt months() {
        return months == 0 ? OptionalInt.empty() : OptionalInt.of(months);
    }
}
