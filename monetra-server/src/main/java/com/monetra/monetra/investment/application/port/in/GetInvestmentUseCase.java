package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.application.query.InvestmentView;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.shared.domain.model.UserId;

public interface GetInvestmentUseCase {

    /**
     * One investment of the user, valued today.
     */
    InvestmentView get(UserId ownerId, InvestmentId investmentId);
}
