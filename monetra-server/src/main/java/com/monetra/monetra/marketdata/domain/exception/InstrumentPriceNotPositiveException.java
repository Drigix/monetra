package com.monetra.monetra.marketdata.domain.exception;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

public class InstrumentPriceNotPositiveException extends DomainValidationException {

    public InstrumentPriceNotPositiveException() {
        super("instrument.price.not-positive", "Instrument price must be greater than zero");
    }
}
