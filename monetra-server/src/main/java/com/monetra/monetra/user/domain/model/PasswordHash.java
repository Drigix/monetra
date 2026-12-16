package com.monetra.monetra.user.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Hashed password. The domain never handles raw passwords.
 */
public record PasswordHash(String value) {

    public PasswordHash {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("user.password-hash.blank", "Password hash must not be blank");
        }
    }

    @Override
    public String toString() {
        return "PasswordHash[****]";
    }
}
