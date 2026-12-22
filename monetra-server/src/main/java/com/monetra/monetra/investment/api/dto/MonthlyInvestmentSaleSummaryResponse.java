package com.monetra.monetra.investment.api.dto;

import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlyInvestmentSaleSummaryResponse(YearMonth period, Currency currency, long count,
                                                   BigDecimal purchaseValue, BigDecimal saleValue, BigDecimal profit) {}
