package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.application.query.InvestmentView;

public interface ReviseInvestmentUseCase {

    InvestmentView revise(ReviseInvestmentCommand command);
}
