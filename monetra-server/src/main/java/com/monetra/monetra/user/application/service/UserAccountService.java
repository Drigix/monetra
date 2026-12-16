package com.monetra.monetra.user.application.service;

import com.monetra.monetra.shared.domain.model.UserId;
import com.monetra.monetra.user.application.port.in.ChangeEmailUseCase;
import com.monetra.monetra.user.application.port.in.ChangePasswordCommand;
import com.monetra.monetra.user.application.port.in.ChangePasswordUseCase;
import com.monetra.monetra.user.application.port.in.GetCurrentUserUseCase;
import com.monetra.monetra.user.application.port.in.UpdateUserPreferencesUseCase;
import com.monetra.monetra.user.application.port.out.PasswordHasher;
import com.monetra.monetra.user.application.port.out.RefreshTokenStore;
import com.monetra.monetra.user.application.port.out.UserRepository;
import com.monetra.monetra.user.application.query.UserView;
import com.monetra.monetra.user.domain.exception.EmailAlreadyUsedException;
import com.monetra.monetra.user.domain.exception.InvalidCredentialsException;
import com.monetra.monetra.user.domain.exception.UserNotFoundException;
import com.monetra.monetra.user.domain.model.Email;
import com.monetra.monetra.user.domain.model.User;
import com.monetra.monetra.user.domain.model.UserPreferences;
import com.monetra.monetra.user.domain.service.PasswordPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserAccountService implements GetCurrentUserUseCase,
        UpdateUserPreferencesUseCase,
        ChangeEmailUseCase,
        ChangePasswordUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final PasswordPolicy passwordPolicy;
    private final RefreshTokenStore refreshTokenStore;

    @Override
    @Transactional(readOnly = true)
    public UserView getCurrentUser(UserId userId) {
        return UserView.from(load(userId));
    }

    @Override
    @Transactional
    public UserView updatePreferences(UserId userId, UserPreferences preferences) {
        User user = load(userId);
        user.updatePreferences(preferences);
        return UserView.from(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserView changeEmail(UserId userId, String rawEmail) {
        User user = load(userId);
        Email email = rawEmail == null || rawEmail.isBlank() ? null : new Email(rawEmail);
        boolean changed = email != null && !user.email().map(email::equals).orElse(false);
        if (changed && userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException(email);
        }
        user.changeEmail(email);
        return UserView.from(userRepository.save(user));
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordCommand command) {
        User user = load(command.userId());
        if (!passwordHasher.matches(command.currentPassword(), user.passwordHash())) {
            throw new InvalidCredentialsException();
        }
        passwordPolicy.validate(command.newPassword());
        user.changePassword(passwordHasher.hash(command.newPassword()));
        userRepository.save(user);
        // Sign out all other sessions
        refreshTokenStore.revokeAll(user.id());
    }

    private User load(UserId userId) {
        return userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }
}
