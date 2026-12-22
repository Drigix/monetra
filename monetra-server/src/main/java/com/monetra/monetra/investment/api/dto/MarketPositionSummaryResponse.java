package com.monetra.monetra.investment.api.dto;

import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;

public record MarketPositionSummaryResponse(InvestmentType type, String instrumentCode, String label,
                                            Currency currency, long count, BigDecimal purchaseValue, BigDecimal currentValue,
                                            BigDecimal profit, BigDecimal profitPercent) {}