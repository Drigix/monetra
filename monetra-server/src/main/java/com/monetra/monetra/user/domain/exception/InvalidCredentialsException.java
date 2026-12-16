package com.monetra.monetra.user.domain.exception;

import com.monetra.monetra.shared.domain.exception.UnauthorizedException;

public class InvalidCredentialsException extends UnauthorizedException {

    public InvalidCredentialsException() {
        super("auth.invalid-credentials", "Invalid username or password");
    }
}
