package com.monetra.monetra.user.infrastructure.security;

import com.monetra.monetra.shared.infrastructure.security.PublicEndpoints;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;

/**
 * Security beans owned by the user module: issuing tokens, hashing passwords and its public endpoints.
 */
@Configuration
class UserSecurityConfig {

    private static final int BCRYPT_STRENGTH = 12;

    @Bean
    PublicEndpoints authPublicEndpoints() {
        return PublicEndpoints.of(HttpMethod.POST, "/api/auth/login", "/api/auth/refresh", "/api/auth/logout");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(BCRYPT_STRENGTH);
    }
}
