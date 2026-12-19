package com.monetra.monetra.marketdata.api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Instruments whose price should be fetched from the market: one from the refresh button, or several.
 */
public record RefreshInstrumentPricesRequest(@NotEmpty List<@NotNull UUID> ids) {
}
