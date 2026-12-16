package com.monetra.monetra.shared.domain.exception;

/**
 * Input data breaks a domain rule (HTTP 400).
 */
public class DomainValidationException extends DomainException {

    public DomainValidationException(String code, String message) {
        super(code, message);
    }
}
