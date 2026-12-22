package com.monetra.monetra.investment.api.dto;

import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public record InterestInvestmentMonthlyResponse(String investmentId, InvestmentType type, String description,
                                                Currency currency, BigDecimal purchaseValue, LocalDate purchaseDate, LocalDate maturityDate,
                                                List<MonthValue> values) {
    /** value is null for months before the purchase or after the maturity (gap on the chart). */
    public record MonthValue(YearMonth period, BigDecimal value) {}
}
