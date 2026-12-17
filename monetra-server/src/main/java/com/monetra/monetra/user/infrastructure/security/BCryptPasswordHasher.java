package com.monetra.monetra.user.infrastructure.security;

import com.monetra.monetra.user.application.port.out.PasswordHasher;
import com.monetra.monetra.user.domain.model.PasswordHash;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Adapter of the {@link PasswordHasher} out port, backed by Spring Security's BCrypt encoder.
 */
@Component
@RequiredArgsConstructor
public class BCryptPasswordHasher implements PasswordHasher {

    private final PasswordEncoder passwordEncoder;

    @Override
    public PasswordHash hash(String rawPassword) {
        return new PasswordHash(passwordEncoder.encode(rawPassword));
    }

    @Override
    public boolean matches(String rawPassword, PasswordHash hash) {
        return rawPassword != null && passwordEncoder.matches(rawPassword, hash.value());
    }
}
