package com.monetra.monetra.shared.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;
import java.util.Base64;
import java.util.Objects;

/**
 * JWT settings from {@code monetra.security.jwt}.
 *
 * @param secret          base64 encoded HMAC key, at least 256 bits (from JWT_SECRET)
 * @param issuer          value of the "iss" claim
 * @param accessTokenTtl  lifetime of an access token (JWT)
 * @param refreshTokenTtl lifetime of a refresh token
 */
@ConfigurationProperties("monetra.security.jwt")
public record JwtProperties(String secret,
                            @DefaultValue("monetra") String issuer,
                            @DefaultValue("15m") Duration accessTokenTtl,
                            @DefaultValue("7d") Duration refreshTokenTtl) {

    private static final int MIN_KEY_BYTES = 32;

    public JwtProperties {
        Objects.requireNonNull(secret, "monetra.security.jwt.secret (JWT_SECRET) must be set");
    }

    public byte[] secretKeyBytes() {
        byte[] key;
        try {
            key = Base64.getDecoder().decode(secret.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("JWT_SECRET must be base64 encoded", ex);
        }
        if (key.length < MIN_KEY_BYTES) {
            throw new IllegalStateException("JWT_SECRET must have at least " + MIN_KEY_BYTES + " bytes (256 bits)");
        }
        return key;
    }
}
