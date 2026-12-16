package com.monetra.monetra.user.domain.exception;

import com.monetra.monetra.shared.domain.exception.ForbiddenException;
import com.monetra.monetra.user.domain.model.Username;

public class UserDisabledException extends ForbiddenException {

    public UserDisabledException(Username username) {
        super("user.disabled", "User " + username + " is disabled");
    }
}
