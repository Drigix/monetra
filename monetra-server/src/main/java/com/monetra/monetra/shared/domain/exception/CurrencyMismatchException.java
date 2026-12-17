package com.monetra.monetra.shared.domain.exception;

import com.monetra.monetra.shared.domain.model.Currency;

/**
 * Thrown when two amounts in different currencies are combined.
 */
public class CurrencyMismatchException extends DomainValidationException {

    public CurrencyMismatchException(Currency expected, Currency actual) {
        super("money.currency.mismatch", "Cannot combine amounts in " + expected + " and " + actual);
    }
}
