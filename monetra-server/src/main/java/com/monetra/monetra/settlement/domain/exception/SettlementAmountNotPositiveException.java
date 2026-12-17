package com.monetra.monetra.settlement.domain.exception;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Settlement amount must be greater than zero; the direction is given by the settlement type.
 */
public class SettlementAmountNotPositiveException extends DomainValidationException {

    public SettlementAmountNotPositiveException() {
        super("settlement.amount.not-positive", "Settlement amount must be greater than zero");
    }
}
