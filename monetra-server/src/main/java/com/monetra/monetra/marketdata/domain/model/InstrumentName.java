package com.monetra.monetra.marketdata.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Display name of an instrument, e.g. {@code XTB S.A.} or {@code Bitcoin}, 1-100 characters after trimming.
 */
public record InstrumentName(String value) {

    public static final int MAX_LENGTH = 100;

    public InstrumentName {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("instrument.name.blank", "Instrument name must not be blank");
        }
        value = value.trim();
        if (value.length() > MAX_LENGTH) {
            throw new DomainValidationException("instrument.name.length",
                    "Instrument name must have at most " + MAX_LENGTH + " characters");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
