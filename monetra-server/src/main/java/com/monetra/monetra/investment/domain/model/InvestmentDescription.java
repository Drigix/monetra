package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Short description of an investment, 2-100 characters after trimming.
 */
public record InvestmentDescription(String value) {

    public static final int MIN_LENGTH = 2;
    public static final int MAX_LENGTH = 100;

    public InvestmentDescription {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("investment.description.blank", "Description must not be blank");
        }
        value = value.trim();
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new DomainValidationException("investment.description.length",
                    "Description must have " + MIN_LENGTH + "-" + MAX_LENGTH + " characters");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
