package com.monetra.monetra.user.application.port.out;

import com.monetra.monetra.user.domain.model.User;

import java.time.Instant;

/**
 * Issues short lived access tokens (JWT).
 */
public interface AccessTokenIssuer {

    IssuedToken issue(User user, Instant issuedAt);
}
