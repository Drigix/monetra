package com.monetra.monetra.marketdata.domain.exception;

import com.monetra.monetra.shared.domain.exception.ConflictException;
import com.monetra.monetra.shared.domain.model.InstrumentCode;

/**
 * The user already has an instrument with this code. Investments point to an instrument only by its code,
 * so a code may be used once per user, whatever the market.
 */
public class InstrumentAlreadyExistsException extends ConflictException {

    public InstrumentAlreadyExistsException(InstrumentCode code) {
        super("instrument.code.exists", "Instrument with code " + code + " already exists");
    }
}
