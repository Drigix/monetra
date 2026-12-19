package com.monetra.monetra.investment.domain.exception;

import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.investment.domain.model.PriceSourceKind;
import com.monetra.monetra.investment.domain.model.ValuationKind;
import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Thrown when a valuation or a price source does not fit the investment type, or when an operation is called
 * for another kind of valuation (e.g. a price update on a deposit).
 */
public class ValuationMismatchException extends DomainValidationException {

    private ValuationMismatchException(String code, String message) {
        super(code, message);
    }

    public static ValuationMismatchException forType(InvestmentType type, ValuationKind given) {
        return new ValuationMismatchException("investment.valuation.type-mismatch",
                "Investment of type " + type + " requires " + type.valuationKind() + " valuation, got " + given);
    }

    public static ValuationMismatchException priceSourceNotAllowed(InvestmentType type, PriceSourceKind given) {
        return new ValuationMismatchException("investment.price-source.not-allowed",
                "Investment of type " + type + " cannot use price source " + given);
    }

    public static ValuationMismatchException forOperation(InvestmentId id, ValuationKind actual, ValuationKind expected) {
        return new ValuationMismatchException("investment.valuation.operation-mismatch",
                "Investment " + id + " has " + actual + " valuation, operation requires " + expected);
    }

    public static ValuationMismatchException priceSourceMismatch(InvestmentId id, PriceSourceKind actual,
                                                                 PriceSourceKind expected) {
        return new ValuationMismatchException("investment.price-source.mismatch",
                "Investment " + id + " uses price source " + actual + ", operation requires " + expected);
    }
}
