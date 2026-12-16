package com.monetra.monetra.user.application.port.in;

public interface SignInUseCase {

    AuthTokens signIn(SignInCommand command);
}
