package com.monetra.monetra.marketdata.domain.exception;

import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.shared.domain.exception.NotFoundException;

/**
 * Instrument does not exist or belongs to another user (both cases look the same to the caller).
 */
public class InstrumentNotFoundException extends NotFoundException {

    public InstrumentNotFoundException(InstrumentId id) {
        super("instrument.not-found", "Instrument " + id + " does not exist");
    }
}
