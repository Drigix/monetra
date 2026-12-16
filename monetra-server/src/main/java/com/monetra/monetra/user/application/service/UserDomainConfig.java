package com.monetra.monetra.user.application.service;

import com.monetra.monetra.user.domain.service.PasswordPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Exposes framework free domain services as Spring beans.
 */
@Configuration
class UserDomainConfig {

    @Bean
    PasswordPolicy passwordPolicy() {
        return new PasswordPolicy();
    }
}
