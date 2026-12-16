package com.monetra.monetra.user.api.dto;

import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.user.domain.model.Language;
import jakarta.validation.constraints.NotNull;

public record UpdatePreferencesRequest(@NotNull Currency baseCurrency, @NotNull Language language) {
}
