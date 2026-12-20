package com.monetra.monetra.settlement.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Read model of summarized settlements grouped by month
 */
public record MonthlySettlementSummaryResponse(
        @JsonFormat(pattern = "yyyy-MM") YearMonth period,
        Currency currency,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal balance
) { }
