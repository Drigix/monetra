package com.monetra.monetra.shared.domain.exception;

/**
 * Caller could not be authenticated (HTTP 401).
 */
public abstract class UnauthorizedException extends DomainException {

    protected UnauthorizedException(String code, String message) {
        super(code, message);
    }
}
