package com.monetra.monetra.user.application.service;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;
import com.monetra.monetra.shared.domain.model.UserId;
import com.monetra.monetra.user.application.port.in.AuthTokens;
import com.monetra.monetra.user.application.port.in.RefreshTokenUseCase;
import com.monetra.monetra.user.application.port.in.SignInCommand;
import com.monetra.monetra.user.application.port.in.SignInUseCase;
import com.monetra.monetra.user.application.port.in.SignOutUseCase;
import com.monetra.monetra.user.application.port.out.AccessTokenIssuer;
import com.monetra.monetra.user.application.port.out.IssuedToken;
import com.monetra.monetra.user.application.port.out.PasswordHasher;
import com.monetra.monetra.user.application.port.out.RefreshTokenStore;
import com.monetra.monetra.user.application.port.out.UserRepository;
import com.monetra.monetra.user.domain.exception.InvalidCredentialsException;
import com.monetra.monetra.user.domain.exception.InvalidRefreshTokenException;
import com.monetra.monetra.user.domain.model.User;
import com.monetra.monetra.user.domain.model.Username;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthenticationService implements SignInUseCase, RefreshTokenUseCase, SignOutUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final AccessTokenIssuer accessTokenIssuer;
    private final RefreshTokenStore refreshTokenStore;
    private final Clock clock;

    @Override
    @Transactional
    public AuthTokens signIn(SignInCommand command) {
        User user = findByUsername(command.username());
        // Same error for unknown user and wrong password, so usernames cannot be guessed
        if (!passwordHasher.matches(command.rawPassword(), user.passwordHash())) {
            throw new InvalidCredentialsException();
        }
        user.ensureCanSignIn();
        return issueTokens(user);
    }

    @Override
    @Transactional
    public AuthTokens refresh(String refreshToken) {
        UserId userId = refreshTokenStore.findOwnerOfValid(refreshToken, clock.instant())
                .orElseThrow(InvalidRefreshTokenException::new);
        refreshTokenStore.revoke(refreshToken);

        User user = userRepository.findById(userId).orElseThrow(InvalidRefreshTokenException::new);
        user.ensureCanSignIn();
        return issueTokens(user);
    }

    @Override
    @Transactional
    public void signOut(String refreshToken) {
        refreshTokenStore.revoke(refreshToken);
    }

    private User findByUsername(String rawUsername) {
        try {
            return userRepository.findByUsername(new Username(rawUsername))
                    .orElseThrow(InvalidCredentialsException::new);
        } catch (DomainValidationException ex) {
            throw new InvalidCredentialsException();
        }
    }

    private AuthTokens issueTokens(User user) {
        Instant now = clock.instant();
        IssuedToken access = accessTokenIssuer.issue(user, now);
        IssuedToken refresh = refreshTokenStore.issue(user.id(), now);
        return new AuthTokens(access.value(), access.expiresAt(), refresh.value(), refresh.expiresAt());
    }
}
