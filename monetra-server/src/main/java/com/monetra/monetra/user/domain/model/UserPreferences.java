package com.monetra.monetra.user.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;
import com.monetra.monetra.shared.domain.model.Currency;

public record UserPreferences(Currency baseCurrency, Language language) {

    public UserPreferences {
        if (baseCurrency == null) {
            throw new DomainValidationException("user.preferences.currency.required", "Base currency is required");
        }
        if (language == null) {
            throw new DomainValidationException("user.preferences.language.required", "Language is required");
        }
    }

    public static UserPreferences defaults() {
        return new UserPreferences(Currency.PLN, Language.PL);
    }
}
