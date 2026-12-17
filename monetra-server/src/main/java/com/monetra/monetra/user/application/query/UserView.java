package com.monetra.monetra.user.application.query;

import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.user.domain.model.Email;
import com.monetra.monetra.user.domain.model.Language;
import com.monetra.monetra.user.domain.model.User;
import com.monetra.monetra.user.domain.model.UserStatus;

import java.time.Instant;

/**
 * Read model of a user, without sensitive data.
 */
public record UserView(String id,
                       String username,
                       String email,
                       UserStatus status,
                       Currency baseCurrency,
                       Language language,
                       Instant createdAt) {

    public static UserView from(User user) {
        return new UserView(
                user.id().asString(),
                user.username().value(),
                user.email().map(Email::value).orElse(null),
                user.status(),
                user.preferences().baseCurrency(),
                user.preferences().language(),
                user.createdAt());
    }
}
