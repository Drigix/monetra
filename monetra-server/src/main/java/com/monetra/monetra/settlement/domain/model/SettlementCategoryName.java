package com.monetra.monetra.settlement.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Name of a settlement category, 2-50 characters after trimming.
 */
public record SettlementCategoryName(String value) {

    public static final int MIN_LENGTH = 2;
    public static final int MAX_LENGTH = 50;

    public SettlementCategoryName {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("settlement.category.name.blank", "Category name must not be blank");
        }
        value = value.trim();
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new DomainValidationException("settlement.category.name.length",
                    "Category name must have " + MIN_LENGTH + "-" + MAX_LENGTH + " characters");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
