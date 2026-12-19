package com.monetra.monetra.marketdata.application.port.out;

import com.monetra.monetra.marketdata.domain.model.PriceOrigin;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Price returned by a market data provider.
 *
 * @param quotedAt when the price was fetched
 */
public record MarketQuote(BigDecimal price, Currency currency, Instant quotedAt, PriceOrigin origin) {

    public MarketQuote {
        Objects.requireNonNull(price, "price");
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(quotedAt, "quotedAt");
        Objects.requireNonNull(origin, "origin");
    }
}
