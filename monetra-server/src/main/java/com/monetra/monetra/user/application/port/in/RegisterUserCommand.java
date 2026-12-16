package com.monetra.monetra.user.application.port.in;

import com.monetra.monetra.user.domain.model.UserPreferences;

/**
 * @param email       optional
 * @param preferences optional, defaults are used when null
 */
public record RegisterUserCommand(String username, String rawPassword, String email, UserPreferences preferences) {

    @Override
    public String toString() {
        return "RegisterUserCommand[username=" + username + ", email=" + email + "]";
    }
}
