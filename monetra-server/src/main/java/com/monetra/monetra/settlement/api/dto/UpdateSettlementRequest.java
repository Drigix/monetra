package com.monetra.monetra.settlement.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.monetra.monetra.settlement.application.port.in.UpdateScope;
import com.monetra.monetra.settlement.domain.model.SettlementDescription;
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
 * Changes one entry or its whole series. The type cannot be changed.
 * With {@code SINGLE} scope {@code dateFrom} is the new month of the entry and {@code dateTo} is ignored.
 *
 * @param scope    optional, {@code SINGLE} when not given (replaces the old {@code updateAllRecords} flag)
 * @param dateTo   optional, equal to {@code dateFrom} when not given
 * @param categoryId optional, the category is cleared when not given
 * @param currency optional, PLN when not given
 */
public record UpdateSettlementRequest(
        UpdateScope scope,
        @NotNull @JsonFormat(pattern = "yyyy-MM") YearMonth dateFrom,
        @JsonFormat(pattern = "yyyy-MM") YearMonth dateTo,
        @NotBlank @Size(min = SettlementDescription.MIN_LENGTH, max = SettlementDescription.MAX_LENGTH) String description,
        UUID categoryId,
        @Size(max = ExternalLink.MAX_LENGTH) String linkUrl,
        @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal amount,
        Currency currency) {
}
