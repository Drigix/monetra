package com.monetra.monetra.investment.domain.exception;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.time.LocalDate;

/**
 * Thrown when a fixed-term investment would mature on or before its purchase date.
 */
public class MaturityBeforePurchaseException extends DomainValidationException {

    public MaturityBeforePurchaseException(LocalDate purchaseDate, LocalDate maturityDate) {
        super("investment.maturity.before-purchase",
                "Maturity date " + maturityDate + " must be after purchase date " + purchaseDate);
    }
}
