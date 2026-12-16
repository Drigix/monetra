package com.monetra.monetra.user.api.rest;

import com.monetra.monetra.user.api.dto.RefreshTokenRequest;
import com.monetra.monetra.user.api.dto.SignInRequest;
import com.monetra.monetra.user.api.dto.TokenResponse;
import com.monetra.monetra.user.api.mapper.UserApiMapper;
import com.monetra.monetra.user.application.port.in.RefreshTokenUseCase;
import com.monetra.monetra.user.application.port.in.SignInCommand;
import com.monetra.monetra.user.application.port.in.SignInUseCase;
import com.monetra.monetra.user.application.port.in.SignOutUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public authentication endpoints. There is no registration endpoint on purpose.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SignInUseCase signInUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final SignOutUseCase signOutUseCase;
    private final UserApiMapper mapper;

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody SignInRequest request) {
        return mapper.toResponse(signInUseCase.signIn(new SignInCommand(request.username(), request.password())));
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return mapper.toResponse(refreshTokenUseCase.refresh(request.refreshToken()));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        signOutUseCase.signOut(request.refreshToken());
    }
}
