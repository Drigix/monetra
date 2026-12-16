package com.monetra.monetra.user.application.port.in;

import java.time.Instant;

public record AuthTokens(String accessToken,
                         Instant accessTokenExpiresAt,
                         String refreshToken,
                         Instant refreshTokenExpiresAt) {

    @Override
    public String toString() {
        return "AuthTokens[accessTokenExpiresAt=" + accessTokenExpiresAt
                + ", refreshTokenExpiresAt=" + refreshTokenExpiresAt + "]";
    }
}
