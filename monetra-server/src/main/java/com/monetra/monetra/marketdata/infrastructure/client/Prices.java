package com.monetra.monetra.marketdata.infrastructure.client;

import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;

/**
 * Parsing helpers shared by the provider adapters.
 */
public final class Prices {

    private Prices() {
    }

    /**
     * @return a positive number, or empty for blank, invalid, zero or negative input
     */
    public static Optional<BigDecimal> positive(Object value) {
        if (!(value instanceof Number) && !(value instanceof String)) {
            return Optional.empty();
        }
        try {
            BigDecimal price = new BigDecimal(value.toString().trim());
            return price.signum() > 0 ? Optional.of(price) : Optional.empty();
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }

    public static Optional<Currency> currency(Object value) {
        if (!(value instanceof String text) || text.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Currency.valueOf(text.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
