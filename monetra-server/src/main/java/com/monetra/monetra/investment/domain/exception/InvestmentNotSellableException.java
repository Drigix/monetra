package com.monetra.monetra.investment.domain.exception;

import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.domain.exception.ConflictException;

/**
 * Thrown when a fixed-term investment (bonds, deposit) or cash is sold; only market-valued types can be sold.
 */
public class InvestmentNotSellableException extends ConflictException {

    public InvestmentNotSellableException(InvestmentId id, InvestmentType type) {
        super("investment.not-sellable", "Investment " + id + " of type " + type + " cannot be sold");
    }
}
