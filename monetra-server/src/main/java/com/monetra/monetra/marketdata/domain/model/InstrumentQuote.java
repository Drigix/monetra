package com.monetra.monetra.marketdata.domain.model;

import com.monetra.monetra.shared.domain.model.Currency;

import java.time.Instant;
import java.util.Objects;

/**
 * Latest known price of an instrument, when it was quoted and where it came from.
 */
public record InstrumentQuote(InstrumentPrice price, Instant quotedAt, PriceOrigin origin) {

    public InstrumentQuote {
        Objects.requireNonNull(price, "price");
        Objects.requireNonNull(quotedAt, "quotedAt");
        Objects.requireNonNull(origin, "origin");
    }

    public static InstrumentQuote manual(InstrumentPrice price, Instant quotedAt) {
        return new InstrumentQuote(price, quotedAt, PriceOrigin.MANUAL);
    }

    public Currency currency() {
        return price.currency();
    }

    public boolean isOlderThan(InstrumentQuote other) {
        return quotedAt.isBefore(other.quotedAt);
    }
}
