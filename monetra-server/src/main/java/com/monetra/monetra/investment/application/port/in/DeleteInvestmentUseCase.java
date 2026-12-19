package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.shared.domain.model.UserId;

public interface DeleteInvestmentUseCase {

    /**
     * Deletes an investment of the user without recording a sale.
     */
    void delete(UserId ownerId, InvestmentId investmentId);
}
