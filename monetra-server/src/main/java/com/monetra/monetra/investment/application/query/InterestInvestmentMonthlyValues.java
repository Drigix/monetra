package com.monetra.monetra.investment.application.query;

import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Read model: value of one bond or deposit at the end of every month of a year.
 *
 * @param values always 12 entries in ascending order
 */
public record InterestInvestmentMonthlyValues(InvestmentId id,
                                              InvestmentType type,
                                              String description,
                                              Currency currency,
                                              BigDecimal purchaseValue,
                                              LocalDate purchaseDate,
                                              LocalDate maturityDate,
                                              List<MonthValue> values) {

    /**
     * @param value null for months before the purchase or after the maturity
     */
    public record MonthValue(YearMonth period, BigDecimal value) {
    }
}
