package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.util.Objects;
import java.util.UUID;

/**
 * Identifier of an investment.
 */
public record InvestmentId(UUID value) {

    public InvestmentId {
        Objects.requireNonNull(value, "value");
    }

    public static InvestmentId newId() {
        return new InvestmentId(UUID.randomUUID());
    }

    public static InvestmentId of(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("investment.id.blank", "Investment id must not be blank");
        }
        try {
            return new InvestmentId(UUID.fromString(value.trim()));
        } catch (IllegalArgumentException ex) {
            throw new DomainValidationException("investment.id.invalid", "Investment id must be a valid UUID");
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
