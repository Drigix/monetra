package com.monetra.monetra.marketdata.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.util.Objects;
import java.util.UUID;

/**
 * Identifier of an instrument.
 */
public record InstrumentId(UUID value) {

    public InstrumentId {
        Objects.requireNonNull(value, "value");
    }

    public static InstrumentId newId() {
        return new InstrumentId(UUID.randomUUID());
    }

    public static InstrumentId of(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("instrument.id.blank", "Instrument id must not be blank");
        }
        try {
            return new InstrumentId(UUID.fromString(value.trim()));
        } catch (IllegalArgumentException ex) {
            throw new DomainValidationException("instrument.id.invalid", "Instrument id must be a valid UUID");
        }
    }

    public String asString() {
        return value.toString();
    }

    @Override
    public String toString() {
        return asString();
    }
}
