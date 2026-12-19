package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Ticker code of an instrument from the marketdata module, e.g. {@code CDR}, {@code AAPL} or {@code BTC/USD}.
 * Stored in upper case, 1-20 characters.
 */
public record InstrumentCode(String value) {

    public static final int MAX_LENGTH = 20;
    private static final Pattern ALLOWED = Pattern.compile("[A-Z0-9./:_-]+");

    public InstrumentCode {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("investment.instrument-code.blank", "Instrument code must not be blank");
        }
        value = value.trim().toUpperCase(Locale.ROOT);
        if (value.length() > MAX_LENGTH) {
            throw new DomainValidationException("investment.instrument-code.length",
                    "Instrument code must have at most " + MAX_LENGTH + " characters");
        }
        if (!ALLOWED.matcher(value).matches()) {
            throw new DomainValidationException("investment.instrument-code.invalid",
                    "Instrument code may contain only letters, digits and . / : _ -");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
