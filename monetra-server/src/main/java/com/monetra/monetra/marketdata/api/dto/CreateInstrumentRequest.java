package com.monetra.monetra.marketdata.api.dto;

import com.monetra.monetra.marketdata.domain.model.InstrumentMarket;
import com.monetra.monetra.shared.domain.model.Currency;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * @param code  ticker without an exchange suffix, e.g. {@code XTB}, {@code SAP}, {@code AAPL}, {@code BTC/USD}
 * @param price starting price of one unit
 */
public record CreateInstrumentRequest(
        @NotNull InstrumentMarket market,
        @NotBlank @Size(max = 20) String code,
        @NotBlank @Size(max = 100) String name,
        @NotNull @Positive @Digits(integer = 17, fraction = 8) BigDecimal price,
        @NotNull Currency currency) {
}
