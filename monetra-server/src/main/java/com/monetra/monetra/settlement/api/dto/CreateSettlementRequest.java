package com.monetra.monetra.settlement.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.monetra.monetra.settlement.domain.model.SettlementDescription;
import com.monetra.monetra.settlement.domain.model.SettlementType;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

/**
 * Creates an income or expense for every month from {@code dateFrom} to {@code dateTo} (format {@code yyyy-MM}).
 *
 * @param categoryId optional
 * @param currency optional, PLN when not given
 */
public record CreateSettlementRequest(
        @NotNull SettlementType type,
        @NotNull @JsonFormat(pattern = "yyyy-MM") YearMonth dateFrom,
        @NotNull @JsonFormat(pattern = "yyyy-MM") YearMonth dateTo,
        @NotBlank @Size(min = SettlementDescription.MIN_LENGTH, max = SettlementDescription.MAX_LENGTH) String description,
        UUID categoryId,
        @Size(max = ExternalLink.MAX_LENGTH) String linkUrl,
        @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal amount,
        Currency currency) {
}
