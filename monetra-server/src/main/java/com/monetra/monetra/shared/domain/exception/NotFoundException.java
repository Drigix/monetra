package com.monetra.monetra.shared.domain.exception;

/**
 * Requested resource does not exist (HTTP 404).
 */
public abstract class NotFoundException extends DomainException {

    protected NotFoundException(String code, String message) {
        super(code, message);
    }
}
