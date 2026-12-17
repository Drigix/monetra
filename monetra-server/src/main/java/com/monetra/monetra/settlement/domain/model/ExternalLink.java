package com.monetra.monetra.settlement.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Optional link attached to a settlement (e.g. an invoice or a shop page), at most 300 characters.
 * Use {@link #ofNullable(String)} to turn blank input into "no link".
 */
public record ExternalLink(String value) {

    public static final int MAX_LENGTH = 300;

    public ExternalLink {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("settlement.link.blank", "Link must not be blank");
        }
        value = value.trim();
        if (value.length() > MAX_LENGTH) {
            throw new DomainValidationException("settlement.link.length",
                    "Link must have at most " + MAX_LENGTH + " characters");
        }
    }

    /**
     * Returns {@code null} for {@code null} or blank input, otherwise a validated link.
     */
    public static ExternalLink ofNullable(String value) {
        return value == null || value.isBlank() ? null : new ExternalLink(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
