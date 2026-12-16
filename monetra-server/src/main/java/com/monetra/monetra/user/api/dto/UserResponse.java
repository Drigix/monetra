package com.monetra.monetra.user.api.dto;

import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.user.domain.model.Language;
import com.monetra.monetra.user.domain.model.UserStatus;

import java.time.Instant;

public record UserResponse(String id,
                           String username,
                           String email,
                           UserStatus status,
                           Currency baseCurrency,
                           Language language,
                           Instant createdAt) {
}
