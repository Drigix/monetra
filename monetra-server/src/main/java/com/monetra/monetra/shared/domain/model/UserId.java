package com.monetra.monetra.shared.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.util.UUID;

/**
 * Identifier of a user, shared by all modules that link data to a user.
 */
public record UserId(String userId) {

    public UserId {
        if (userId == null || userId.isBlank()) {
            throw new DomainValidationException("user.id.blank", "User id must not be blank");
        }
    }

    public static UserId newId() {
        return new UserId(UUID.randomUUID().toString());
    }

    @Override
    public String toString() {
        return userId;
    }
}
