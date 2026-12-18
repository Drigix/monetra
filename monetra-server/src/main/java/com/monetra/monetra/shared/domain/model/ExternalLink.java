package com.monetra.monetra.shared.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Optional link attached to a record (e.g. an invoice, a shop page or an offer), at most 300 characters.
 * Use {@link #ofNullable(String)} to turn blank input into "no link".
 */
public record ExternalLink(String value) {

    public static final int MAX_LENGTH = 300;

    public ExternalLink {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("link.blank", "Link must not be blank");
        }
        value = value.trim();
        if (value.length() > MAX_LENGTH) {
            throw new DomainValidationException("link.length",
                    "Link must have at most " + MAX_LENGTH + " characters");
        }
    }

    public static ExternalLink ofNullable(String value) {
        return value == null || value.isBlank() ? null : new ExternalLink(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
