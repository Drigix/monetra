package com.monetra.monetra.investment.domain.exception;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Thrown when an investment is sold for a negative amount. Zero is allowed (the asset became worthless).
 */
public class SaleValueNegativeException extends DomainValidationException {

    public SaleValueNegativeException() {
        super("investment.sale.value-negative", "Sale value must not be negative");
    }
}
