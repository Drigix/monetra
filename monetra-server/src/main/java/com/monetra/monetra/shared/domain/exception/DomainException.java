package com.monetra.monetra.shared.domain.exception;

/**
 * Base class for all business rule violations. The {@code code} is a stable,
 * machine readable key that the client can use for translations.
 */
public abstract class DomainException extends RuntimeException {

    private final String code;

    protected DomainException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
