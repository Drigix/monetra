package com.monetra.monetra.user.application.port.out;

import com.monetra.monetra.user.domain.model.PasswordHash;

public interface PasswordHasher {

    PasswordHash hash(String rawPassword);

    boolean matches(String rawPassword, PasswordHash hash);
}
