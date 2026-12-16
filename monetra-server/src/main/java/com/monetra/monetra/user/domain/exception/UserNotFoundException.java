package com.monetra.monetra.user.domain.exception;

import com.monetra.monetra.shared.domain.exception.NotFoundException;
import com.monetra.monetra.shared.domain.model.UserId;

public class UserNotFoundException extends NotFoundException {

    public UserNotFoundException(UserId userId) {
        super("user.not-found", "User " + userId + " does not exist");
    }
}
