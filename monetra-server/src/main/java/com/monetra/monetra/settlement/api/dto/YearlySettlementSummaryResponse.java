package com.monetra.monetra.settlement.api.dto;

import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;

/**
 * Read model of summarized settlements grouped by year
 */
public record YearlySettlementSummaryResponse(
        int year,
        Currency currency,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal balance
) { }
