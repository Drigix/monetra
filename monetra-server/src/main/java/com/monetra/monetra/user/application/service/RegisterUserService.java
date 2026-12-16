package com.monetra.monetra.user.application.service;

import com.monetra.monetra.shared.domain.model.UserId;
import com.monetra.monetra.user.application.port.in.RegisterUserCommand;
import com.monetra.monetra.user.application.port.in.RegisterUserUseCase;
import com.monetra.monetra.user.application.port.out.PasswordHasher;
import com.monetra.monetra.user.application.port.out.UserRepository;
import com.monetra.monetra.user.domain.event.UserRegistered;
import com.monetra.monetra.user.domain.exception.EmailAlreadyUsedException;
import com.monetra.monetra.user.domain.exception.UserAlreadyExistsException;
import com.monetra.monetra.user.domain.model.Email;
import com.monetra.monetra.user.domain.model.User;
import com.monetra.monetra.user.domain.model.Username;
import com.monetra.monetra.user.domain.service.PasswordPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RegisterUserService implements RegisterUserUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final PasswordPolicy passwordPolicy;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    @Override
    @Transactional
    public UserId register(RegisterUserCommand command) {
        Username username = new Username(command.username());
        Email email = command.email() == null || command.email().isBlank() ? null : new Email(command.email());

        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException(username);
        }
        if (email != null && userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException(email);
        }
        passwordPolicy.validate(command.rawPassword());

        Instant now = clock.instant();
        User user = User.register(username, email, passwordHasher.hash(command.rawPassword()), command.preferences(), now);
        userRepository.save(user);

        // Delivered to listeners of other modules (Spring Modulith event publication registry)
        eventPublisher.publishEvent(new UserRegistered(user.id(), now));
        return user.id();
    }
}
