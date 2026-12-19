package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.application.query.InvestmentSaleView;

public interface SellInvestmentUseCase {

    /**
     * Records the sale, removes the investment and publishes
     * {@link com.monetra.monetra.investment.domain.event.InvestmentSold}, all in one transaction.
     */
    InvestmentSaleView sell(SellInvestmentCommand command);
}
