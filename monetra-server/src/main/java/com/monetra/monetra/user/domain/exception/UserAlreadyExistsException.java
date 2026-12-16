package com.monetra.monetra.user.domain.exception;

import com.monetra.monetra.shared.domain.exception.ConflictException;
import com.monetra.monetra.user.domain.model.Username;

public class UserAlreadyExistsException extends ConflictException {

    public UserAlreadyExistsException(Username username) {
        super("user.username.taken", "Username " + username + " is already taken");
    }
}
