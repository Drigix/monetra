package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.application.query.InvestmentView;

public interface OpenInvestmentUseCase {

    InvestmentView open(OpenInvestmentCommand command);
}
