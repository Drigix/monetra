package com.monetra.monetra.user.domain.service;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

/**
 * Rules for a raw password, checked before it is hashed.
 */
public class PasswordPolicy {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 72; // BCrypt limit

    public void validate(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < MIN_LENGTH || rawPassword.length() > MAX_LENGTH) {
            throw new DomainValidationException("user.password.length",
                    "Password must have " + MIN_LENGTH + "-" + MAX_LENGTH + " characters");
        }
        boolean hasLetter = rawPassword.chars().anyMatch(Character::isLetter);
        boolean hasDigit = rawPassword.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            throw new DomainValidationException("user.password.weak",
                    "Password must contain at least one letter and one digit");
        }
    }
}
