package com.monetra.monetra.marketdata.domain.exception;

import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.shared.domain.exception.NotFoundException;

public class InstrumentIconNotFoundException extends NotFoundException {

    public InstrumentIconNotFoundException(InstrumentId id) {
        super("instrument.icon.not-found", "Instrument " + id + " has no icon");
    }
}
