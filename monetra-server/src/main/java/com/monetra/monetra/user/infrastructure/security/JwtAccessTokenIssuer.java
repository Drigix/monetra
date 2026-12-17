package com.monetra.monetra.user.infrastructure.security;

import com.monetra.monetra.shared.infrastructure.security.JwtProperties;
import com.monetra.monetra.user.application.port.out.AccessTokenIssuer;
import com.monetra.monetra.user.application.port.out.IssuedToken;
import com.monetra.monetra.user.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Adapter of the {@link AccessTokenIssuer} out port: signs short lived JWTs with HS256.
 * The subject is the user id, which {@code @CurrentUserId} reads back in controllers.
 */
@Component
@RequiredArgsConstructor
public class JwtAccessTokenIssuer implements AccessTokenIssuer {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties properties;

    @Override
    public IssuedToken issue(User user, Instant issuedAt) {
        Instant expiresAt = issuedAt.plus(properties.accessTokenTtl());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .subject(user.id().asString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("username", user.username().value())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new IssuedToken(token, expiresAt);
    }
}
