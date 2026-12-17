package com.monetra.monetra.shared.infrastructure.security;

import org.springframework.http.HttpMethod;

import java.util.List;

/**
 * Endpoints that a module exposes without authentication.
 * Each module declares its own bean, so the shared security config does not need to know module paths.
 *
 * @param method   HTTP method, or null for any method
 * @param patterns path patterns, e.g. {@code /api/auth/login}
 */
public record PublicEndpoints(HttpMethod method, List<String> patterns) {

    public PublicEndpoints {
        patterns = List.copyOf(patterns);
    }

    public static PublicEndpoints of(HttpMethod method, String... patterns) {
        return new PublicEndpoints(method, List.of(patterns));
    }

    public static PublicEndpoints anyMethod(String... patterns) {
        return new PublicEndpoints(null, List.of(patterns));
    }
}
