package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.application.query.InterestInvestmentMonthlyValues;
import com.monetra.monetra.investment.application.query.InvestmentTypeSummary;
import com.monetra.monetra.investment.application.query.MarketPositionSummary;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.List;

public interface SummarizeInvestmentsUseCase {
    /** Purchase and current value per type of investments active today. */
    List<InvestmentTypeSummary> summarizeByType(UserId ownerId, Currency currency);

    /** Market investments active today grouped into positions, largest purchase value first. */
    List<MarketPositionSummary> summarizeMarketPositions(UserId ownerId, Currency currency);

    /** Value of each bond and deposit active in the year at the end of every month of the year. */
    List<InterestInvestmentMonthlyValues> summarizeInterestByMonth(UserId ownerId, int year, Currency currency);
}
