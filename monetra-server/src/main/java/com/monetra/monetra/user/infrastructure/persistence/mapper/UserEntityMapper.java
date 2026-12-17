package com.monetra.monetra.user.infrastructure.persistence.mapper;

import com.monetra.monetra.shared.domain.model.UserId;
import com.monetra.monetra.user.domain.model.Email;
import com.monetra.monetra.user.domain.model.PasswordHash;
import com.monetra.monetra.user.domain.model.User;
import com.monetra.monetra.user.domain.model.UserPreferences;
import com.monetra.monetra.user.domain.model.Username;
import com.monetra.monetra.user.infrastructure.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

/**
 * Maps between the {@link User} aggregate and {@link UserEntity}.
 * Written by hand because the aggregate is built through factory methods and value objects.
 */
@Component
public class UserEntityMapper {

    public User toDomain(UserEntity entity) {
        return User.restore(
                new UserId(entity.getId()),
                new Username(entity.getUsername()),
                entity.getEmail() == null ? null : new Email(entity.getEmail()),
                new PasswordHash(entity.getPassword()),
                entity.getStatus(),
                new UserPreferences(entity.getBaseCurrency(), entity.getLanguage()),
                entity.getCreatedAt());
    }

    /**
     * Copies the aggregate state onto a new or managed entity. Id, version and roles are not touched.
     */
    public void copyToEntity(User user, UserEntity entity) {
        entity.setUsername(user.username().value());
        entity.setEmail(user.email().map(Email::value).orElse(null));
        entity.setPassword(user.passwordHash().value());
        entity.setStatus(user.status());
        entity.setBaseCurrency(user.preferences().baseCurrency());
        entity.setLanguage(user.preferences().language());
        entity.setCreatedAt(user.createdAt());
    }
}
