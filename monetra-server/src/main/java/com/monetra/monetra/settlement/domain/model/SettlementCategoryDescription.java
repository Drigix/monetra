package com.monetra.monetra.settlement.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Short description of an income or expense category, 2-100 characters after trimming.
 */
public record SettlementCategoryDescription(String value) {

    public static final int MIN_LENGTH = 2;
    public static final int MAX_LENGTH = 100;

    public SettlementCategoryDescription {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("settlement.category.description.blank", "Description must not be blank");
        }
        value = value.trim();
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new DomainValidationException("settlement.category.description.length",
                    "Description must have " + MIN_LENGTH + "-" + MAX_LENGTH + " characters");
        }
    }

    /**
     * Turns blank input into "no description".
     */
    public static SettlementCategoryDescription ofNullable(String value) {
        return value == null || value.isBlank() ? null : new SettlementCategoryDescription(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
