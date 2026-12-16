package com.monetra.monetra.shared.api;

import com.monetra.monetra.shared.domain.exception.UnauthorizedException;

/**
 * Thrown when an endpoint requires the current user but the request is not authenticated.
 */
public class MissingAuthenticationException extends UnauthorizedException {

    public MissingAuthenticationException() {
        super("auth.missing", "Authentication is required");
    }
}
