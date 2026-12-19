package com.monetra.monetra.marketdata.domain.exception;

import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.shared.domain.exception.ConflictException;
import com.monetra.monetra.shared.domain.model.Currency;

/**
 * A provider returned a price in another currency than the instrument. Prices are not converted,
 * so such a refresh counts as failed.
 */
public class QuoteCurrencyMismatchException extends ConflictException {

    public QuoteCurrencyMismatchException(InstrumentId id, Currency expected, Currency actual) {
        super("instrument.quote.currency-mismatch",
                "Instrument " + id + " is priced in " + expected + ", the provider returned " + actual);
    }
}
