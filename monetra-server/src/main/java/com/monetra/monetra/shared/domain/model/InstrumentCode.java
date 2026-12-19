package com.monetra.monetra.shared.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Ticker code of a marketdata instrument, shared by the marketdata and investment modules,
 * e.g. {@code CDR}, {@code AAPL} or {@code BTC/USD}. Entered without an exchange suffix (the price adapters add it).
 * Stored in upper case, 1-20 characters.
 */
public record InstrumentCode(String value) {

    public static final int MAX_LENGTH = 20;
    private static final Pattern ALLOWED = Pattern.compile("[A-Z0-9./:_-]+");

    public InstrumentCode {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("instrument-code.blank", "Instrument code must not be blank");
        }
        value = value.trim().toUpperCase(Locale.ROOT);
        if (value.length() > MAX_LENGTH) {
            throw new DomainValidationException("instrument-code.length",
                    "Instrument code must have at most " + MAX_LENGTH + " characters");
        }
        if (!ALLOWED.matcher(value).matches()) {
            throw new DomainValidationException("instrument-code.invalid",
                    "Instrument code may contain only letters, digits and . / : _ -");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
