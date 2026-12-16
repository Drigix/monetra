package com.monetra.monetra.shared.domain.exception;

/**
 * Caller is authenticated but not allowed to perform the operation (HTTP 403).
 */
public abstract class ForbiddenException extends DomainException {

    protected ForbiddenException(String code, String message) {
        super(code, message);
    }
}
