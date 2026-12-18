package com.monetra.monetra.settlement.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.util.Objects;
import java.util.UUID;

/**
 * Identifier of a single settlement entry (one month).
 */
public record SettlementId(UUID value) {

    public SettlementId {
        Objects.requireNonNull(value, "value");
    }

    public static SettlementId newId() {
        return new SettlementId(UUID.randomUUID());
    }

    public static SettlementId of(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("settlement.id.blank", "Settlement id must not be blank");
        }
        try {
            return new SettlementId(UUID.fromString(value.trim()));
        } catch (IllegalArgumentException ex) {
            throw new DomainValidationException("settlement.id.invalid", "Settlement id must be a valid UUID");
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
