package com.monetra.monetra.investment.api.dto;

import com.monetra.monetra.shared.domain.model.Currency;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Sells the whole investment.
 *
 * @param saleValue what was received for the whole position
 * @param currency  optional, PLN when not given; must be the investment currency
 */
public record SellInvestmentRequest(
        @NotNull @PositiveOrZero @Digits(integer = 17, fraction = 2) BigDecimal saleValue,
        @NotNull LocalDate saleDate,
        Currency currency) {
}
