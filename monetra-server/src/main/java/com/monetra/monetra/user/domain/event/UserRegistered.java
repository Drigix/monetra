package com.monetra.monetra.user.domain.event;

import com.monetra.monetra.shared.domain.model.UserId;

import java.time.Instant;

/**
 * Published after a new user has been registered.
 */
public record UserRegistered(UserId userId, Instant occurredAt) {
}
