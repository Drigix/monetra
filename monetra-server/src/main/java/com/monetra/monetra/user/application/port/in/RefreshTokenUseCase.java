package com.monetra.monetra.user.application.port.in;

/**
 * Exchanges a valid refresh token for a new token pair. The old refresh token is revoked (rotation).
 */
public interface RefreshTokenUseCase {

    AuthTokens refresh(String refreshToken);
}
