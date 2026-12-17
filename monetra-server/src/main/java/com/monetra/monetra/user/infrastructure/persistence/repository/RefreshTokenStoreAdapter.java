package com.monetra.monetra.user.infrastructure.persistence.repository;

import com.monetra.monetra.shared.domain.model.UserId;
import com.monetra.monetra.user.application.port.out.IssuedToken;
import com.monetra.monetra.user.application.port.out.RefreshTokenStore;
import com.monetra.monetra.user.infrastructure.persistence.entity.RefreshTokenEntity;
import com.monetra.monetra.shared.infrastructure.security.JwtProperties;
import com.monetra.monetra.user.infrastructure.security.TokenHashing;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

/**
 * Adapter of the {@link RefreshTokenStore} out port.
 * A refresh token is a technical detail of authentication, so it has no domain model: it exists only here.
 */
@Repository
@RequiredArgsConstructor
public class RefreshTokenStoreAdapter implements RefreshTokenStore {

    private final SpringDataRefreshTokenRepository repository;
    private final JwtProperties properties;
    private final Clock clock;
    private final PlatformTransactionManager transactionManager;

    @Override
    public IssuedToken issue(UserId userId, Instant issuedAt) {
        String token = TokenHashing.newOpaqueToken();
        Instant expiresAt = issuedAt.plus(properties.refreshTokenTtl());
        repository.save(new RefreshTokenEntity(userId.value(), TokenHashing.sha256(token), issuedAt, expiresAt));
        return new IssuedToken(token, expiresAt);
    }

    @Override
    public Optional<UserId> findOwnerOfValid(String refreshToken, Instant now) {
        Optional<RefreshTokenEntity> stored = repository.findByTokenHash(TokenHashing.sha256(refreshToken));
        if (stored.isEmpty()) {
            return Optional.empty();
        }
        RefreshTokenEntity token = stored.get();
        if (token.isRevoked()) {
            // Reuse of a revoked token means it was probably stolen: sign the owner out everywhere.
            // Runs in its own transaction, so it is not rolled back when the caller rejects the request.
            requiresNewTransaction().executeWithoutResult(status -> repository.revokeAllByUserId(token.getUserId(), now));
            return Optional.empty();
        }
        return token.isValidAt(now) ? Optional.of(new UserId(token.getUserId())) : Optional.empty();
    }

    @Override
    public void revoke(String refreshToken) {
        repository.findByTokenHash(TokenHashing.sha256(refreshToken))
                .ifPresent(token -> token.revoke(clock.instant()));
    }

    /**
     * A separate transaction for revoking all sessions on token reuse. The auto-configured
     * TransactionTemplate bean joins the caller's transaction (REQUIRED), which would be rolled back.
     */
    private TransactionTemplate requiresNewTransaction() {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return template;
    }

    @Override
    public void revokeAll(UserId userId) {
        repository.revokeAllByUserId(userId.value(), clock.instant());
    }
}
