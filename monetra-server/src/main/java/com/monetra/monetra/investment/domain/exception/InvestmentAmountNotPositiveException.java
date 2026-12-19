package com.monetra.monetra.investment.domain.exception;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Thrown when an amount or a price of an investment is zero or negative.
 */
public class InvestmentAmountNotPositiveException extends DomainValidationException {

    public InvestmentAmountNotPositiveException(String what) {
        super("investment.amount.not-positive", "Investment " + what + " must be greater than zero");
    }
}
