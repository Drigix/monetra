package com.monetra.monetra.settlement.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.util.Objects;
import java.util.UUID;

public record SettlementCategoryId(UUID value) {

    public SettlementCategoryId {
        Objects.requireNonNull(value, "value");
    }

    public static SettlementCategoryId newId() {
        return new SettlementCategoryId(UUID.randomUUID());
    }

    public static SettlementCategoryId of(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("settlement.category.id.blank", "Settlement category id must not be blank");
        }
        try {
            return new SettlementCategoryId(UUID.fromString(value.trim()));
        } catch (IllegalArgumentException ex) {
            throw new DomainValidationException("settlement.category.id.invalid", "Settlement category id must be a valid UUID");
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
