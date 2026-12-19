package com.monetra.monetra.investment.api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Investments whose price should be read from their link (the old gold and silver refresh).
 */
public record RefreshLinkPricesRequest(@NotEmpty List<@NotNull UUID> ids) {
}
