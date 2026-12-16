package com.monetra.monetra.user.domain.exception;

import com.monetra.monetra.shared.domain.exception.UnauthorizedException;

public class InvalidRefreshTokenException extends UnauthorizedException {

    public InvalidRefreshTokenException() {
        super("auth.invalid-refresh-token", "Refresh token is invalid or expired");
    }
}
