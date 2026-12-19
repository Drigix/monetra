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
 * Everything except the code, which never changes. A changed price or currency is a manual price update
 * and refreshes the attached investments.
 */
public record UpdateInstrumentRequest(
        @NotNull InstrumentMarket market,
        @NotBlank @Size(max = 100) String name,
        @NotNull @Positive @Digits(integer = 17, fraction = 8) BigDecimal price,
        @NotNull Currency currency) {
}
