package com.monetra.monetra.user.domain.model;

import com.monetra.monetra.shared.domain.model.UserId;
import com.monetra.monetra.user.domain.exception.UserDisabledException;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * User aggregate root.
 */
public class User {

    private final UserId id;
    private final Username username;
    private Email email;
    private PasswordHash passwordHash;
    private UserStatus status;
    private UserPreferences preferences;
    private final Instant createdAt;

    private User(UserId id,
                 Username username,
                 Email email,
                 PasswordHash passwordHash,
                 UserStatus status,
                 UserPreferences preferences,
                 Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.username = Objects.requireNonNull(username, "username");
        this.email = email;
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
        this.status = Objects.requireNonNull(status, "status");
        this.preferences = Objects.requireNonNull(preferences, "preferences");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    /**
     * Creates a new, active user. E-mail and preferences are optional.
     */
    public static User register(Username username,
                                Email email,
                                PasswordHash passwordHash,
                                UserPreferences preferences,
                                Instant createdAt) {
        return new User(
                UserId.newId(),
                username,
                email,
                passwordHash,
                UserStatus.ACTIVE,
                preferences != null ? preferences : UserPreferences.defaults(),
                createdAt);
    }

    /**
     * Rebuilds an existing user, e.g. from persistence. Does not apply registration rules.
     */
    public static User restore(UserId id,
                               Username username,
                               Email email,
                               PasswordHash passwordHash,
                               UserStatus status,
                               UserPreferences preferences,
                               Instant createdAt) {
        return new User(id, username, email, passwordHash, status, preferences, createdAt);
    }

    public void changePassword(PasswordHash newHash) {
        this.passwordHash = Objects.requireNonNull(newHash, "newHash");
    }

    public void changeEmail(Email newEmail) {
        this.email = newEmail;
    }

    public void updatePreferences(UserPreferences newPreferences) {
        this.preferences = Objects.requireNonNull(newPreferences, "newPreferences");
    }

    public void disable() {
        this.status = UserStatus.DISABLED;
    }

    public void enable() {
        this.status = UserStatus.ACTIVE;
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    public void ensureCanSignIn() {
        if (!isActive()) {
            throw new UserDisabledException(username);
        }
    }

    public UserId id() {
        return id;
    }

    public Username username() {
        return username;
    }

    public Optional<Email> email() {
        return Optional.ofNullable(email);
    }

    public PasswordHash passwordHash() {
        return passwordHash;
    }

    public UserStatus status() {
        return status;
    }

    public UserPreferences preferences() {
        return preferences;
    }

    public Instant createdAt() {
        return createdAt;
    }

    /**
     * Aggregates are equal when they have the same identity.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof User other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
