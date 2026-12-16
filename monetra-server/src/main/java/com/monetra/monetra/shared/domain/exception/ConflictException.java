package com.monetra.monetra.shared.domain.exception;

/**
 * Operation conflicts with the current state, e.g. a duplicate (HTTP 409).
 */
public abstract class ConflictException extends DomainException {

    protected ConflictException(String code, String message) {
        super(code, message);
    }
}
