package com.monetra.monetra.user.application.port.in;

/**
 * Changes the password after checking the current one. All refresh tokens of the user are revoked.
 */
public interface ChangePasswordUseCase {

    void changePassword(ChangePasswordCommand command);
}
