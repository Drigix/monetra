package com.monetra.monetra.user.application.port.in;

import com.monetra.monetra.shared.domain.model.UserId;

/**
 * Creates a new account. Internal use only: there is no public registration endpoint.
 */
public interface RegisterUserUseCase {

    UserId register(RegisterUserCommand command);
}
