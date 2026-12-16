package com.monetra.monetra.user.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * E-mail address, stored trimmed and lowercase.
 */
public record Email(String value) {

    private static final Pattern FORMAT = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int MAX_LENGTH = 254;

    public Email {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("user.email.blank", "E-mail must not be blank");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
        if (value.length() > MAX_LENGTH || !FORMAT.matcher(value).matches()) {
            throw new DomainValidationException("user.email.invalid", "E-mail has an invalid format");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
