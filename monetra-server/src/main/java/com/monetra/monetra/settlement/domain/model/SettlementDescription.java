package com.monetra.monetra.settlement.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Short description of an income or expense, 2-100 characters after trimming.
 */
public record SettlementDescription(String value) {

    public static final int MIN_LENGTH = 2;
    public static final int MAX_LENGTH = 100;

    public SettlementDescription {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("settlement.description.blank", "Description must not be blank");
        }
        value = value.trim();
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new DomainValidationException("settlement.description.length",
                    "Description must have " + MIN_LENGTH + "-" + MAX_LENGTH + " characters");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
