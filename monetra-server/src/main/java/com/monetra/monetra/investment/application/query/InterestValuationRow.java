package com.monetra.monetra.investment.application.query;

import com.monetra.monetra.investment.domain.model.InterestValuation;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.investment.domain.service.InterestCalculator;
import com.monetra.monetra.shared.domain.model.Money;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Fields of a bond or deposit needed to value it, read without loading the whole aggregate.
 * The value is calculated by the domain {@link InterestCalculator}, not in SQL.
 */
public record InterestValuationRow(InvestmentId id,
                                   InvestmentType type,
                                   String description,
                                   LocalDate purchaseDate,
                                   InterestValuation valuation) {

    /** Value with interest on the given day (capped at the maturity date). */
    public Money valueAt(LocalDate date) {
        return InterestCalculator.valueAt(valuation, purchaseDate, date);
    }

    /** True from the month of the purchase to the month of the maturity, both included. */
    public boolean isActiveIn(YearMonth month) {
        return !month.isBefore(YearMonth.from(purchaseDate)) && !month.isAfter(YearMonth.from(valuation.maturityDate()));
    }
}
