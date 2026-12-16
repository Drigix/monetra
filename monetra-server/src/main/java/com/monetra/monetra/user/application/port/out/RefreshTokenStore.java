package com.monetra.monetra.user.application.port.out;

import com.monetra.monetra.shared.domain.model.UserId;

import java.time.Instant;
import java.util.Optional;

/**
 * Stores long lived refresh tokens. Implementations should store only a hash of the token.
 */
public interface RefreshTokenStore {

    IssuedToken issue(UserId userId, Instant issuedAt);

    /**
     * @return owner of the token if it exists, is not revoked and has not expired at {@code now}
     */
    Optional<UserId> findOwnerOfValid(String refreshToken, Instant now);

    void revoke(String refreshToken);

    void revokeAll(UserId userId);
}
