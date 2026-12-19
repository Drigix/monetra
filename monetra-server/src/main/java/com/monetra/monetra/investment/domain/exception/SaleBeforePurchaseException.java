package com.monetra.monetra.investment.domain.exception;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.time.LocalDate;

/**
 * Thrown when the sale date is before the purchase date.
 */
public class SaleBeforePurchaseException extends DomainValidationException {

    public SaleBeforePurchaseException(LocalDate purchaseDate, LocalDate saleDate) {
        super("investment.sale.before-purchase",
                "Sale date " + saleDate + " must not be before purchase date " + purchaseDate);
    }
}
