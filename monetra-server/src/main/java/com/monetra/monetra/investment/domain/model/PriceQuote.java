package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.shared.domain.model.Currency;

import java.time.Instant;
import java.util.Objects;

/**
 * Latest known unit price of an asset and the moment it was quoted.
 */
public record PriceQuote(UnitPrice unitPrice, Instant quotedAt) {

    public PriceQuote {
        Objects.requireNonNull(unitPrice, "unitPrice");
        Objects.requireNonNull(quotedAt, "quotedAt");
    }

    public Currency currency() {
        return unitPrice.currency();
    }

    public boolean isOlderThan(PriceQuote other) {
        return quotedAt.isBefore(other.quotedAt);
    }
}
