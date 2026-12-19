package com.monetra.monetra.investment.domain.exception;

import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.shared.domain.exception.NotFoundException;

/**
 * Investment does not exist or belongs to another user (both cases look the same to the caller).
 */
public class InvestmentNotFoundException extends NotFoundException {

    public InvestmentNotFoundException(InvestmentId id) {
        super("investment.not-found", "Investment " + id + " does not exist");
    }
}
