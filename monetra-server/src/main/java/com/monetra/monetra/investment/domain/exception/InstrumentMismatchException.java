package com.monetra.monetra.investment.domain.exception;

import com.monetra.monetra.investment.domain.model.InstrumentCode;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.shared.domain.exception.ConflictException;

/**
 * Thrown when a price for another instrument is applied, or when the user tries to change the instrument code,
 * which is fixed once chosen.
 */
public class InstrumentMismatchException extends ConflictException {

    public InstrumentMismatchException(InvestmentId id, InstrumentCode attached, InstrumentCode requested) {
        super("investment.instrument.mismatch",
                "Investment " + id + " is attached to instrument " + attached + ", not " + requested);
    }
}
