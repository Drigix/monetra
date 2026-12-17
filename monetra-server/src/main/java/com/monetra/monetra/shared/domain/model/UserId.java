package com.monetra.monetra.shared.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.util.Objects;
import java.util.UUID;

/**
 * Identifier of a user, shared by all modules that link data to a user.
 * Backed by a UUID (database column type {@code uuid}); {@link #of(String)} and {@link #asString()}
 * convert from and to the text form used in JWT subjects and the REST API.
 */
public record UserId(UUID value) {

    public UserId {
        Objects.requireNonNull(value, "value");
    }

    public static UserId newId() {
        return new UserId(UUID.randomUUID());
    }

    public static UserId of(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("user.id.blank", "User id must not be blank");
        }
        try {
            return new UserId(UUID.fromString(value.trim()));
        } catch (IllegalArgumentException ex) {
            throw new DomainValidationException("user.id.invalid", "User id must be a valid UUID");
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
