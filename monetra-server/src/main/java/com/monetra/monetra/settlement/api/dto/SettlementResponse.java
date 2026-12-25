package com.monetra.monetra.settlement.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.monetra.monetra.settlement.domain.model.SettlementOrigin;
import com.monetra.monetra.settlement.domain.model.SettlementType;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * @param seriesId {@code null} for a single-month entry
 * @param categoryId {@code null} when no category was chosen
 * @param period   month of the entry, format {@code yyyy-MM}
 * @param editable {@code false} for entries created from an investment sale
 */
public record SettlementResponse(String id,
                                 String seriesId,
                                 String categoryId,
                                 SettlementType type,
                                 @JsonFormat(pattern = "yyyy-MM") YearMonth period,
                                 String description,
                                 String linkUrl,
                                 BigDecimal amount,
                                 Currency currency,
                                 SettlementOrigin origin,
                                 boolean editable) {
}
