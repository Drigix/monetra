package com.monetra.monetra.user.domain.exception;

import com.monetra.monetra.shared.domain.exception.ConflictException;
import com.monetra.monetra.user.domain.model.Email;

public class EmailAlreadyUsedException extends ConflictException {

    public EmailAlreadyUsedException(Email email) {
        super("user.email.taken", "E-mail is already used by another account");
    }
}
