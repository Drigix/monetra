package com.monetra.monetra.marketdata.domain.exception;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Uploaded icon is empty, too large or not a PNG, JPEG or WEBP image.
 */
public class InstrumentIconInvalidException extends DomainValidationException {

    public InstrumentIconInvalidException(String code, String message) {
        super(code, message);
    }
}
