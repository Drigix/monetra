package com.monetra.monetra.user.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Login name. Stored trimmed and lowercase, 3 to 50 characters of [a-z0-9._-].
 */
public record Username(String value) {

    private static final Pattern ALLOWED = Pattern.compile("^[a-z0-9._-]{3,50}$");

    public Username {
        if (value == null) {
            throw new DomainValidationException("user.username.blank", "Username must not be blank");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED.matcher(value).matches()) {
            throw new DomainValidationException("user.username.invalid",
                    "Username must have 3-50 characters: letters, digits, '.', '_' or '-'");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
