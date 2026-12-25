package com.monetra.monetra.investment.api.dto;

import com.monetra.monetra.shared.domain.model.Currency;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * @param unitPrice current price of one unit
 * @param currency  optional, the price currency of the investment when not given; must be that currency
 */
public record SetManualPriceRequest(
        @NotNull @Positive @Digits(integer = 17, fraction = 8) BigDecimal unitPrice,
        Currency currency) {
}
