package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.application.query.MonthlyInvestmentSaleSummary;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.List;

public interface SummarizeInvestmentSalesUseCase {
    /** Sums of every month of the year, always 12 entries (zero for months without sales); all types when type is null. */
    List<MonthlyInvestmentSaleSummary> summarizeByMonth(UserId ownerId, int year, InvestmentType type, Currency currency);
}
