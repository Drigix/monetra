package com.monetra.monetra.user.application.port.out;

import java.time.Instant;

public record IssuedToken(String value, Instant expiresAt) {

    @Override
    public String toString() {
        return "IssuedToken[expiresAt=" + expiresAt + "]";
    }
}
