package com.monetra.monetra.user.api.rest;

import com.monetra.monetra.shared.api.CurrentUserId;
import com.monetra.monetra.shared.domain.model.UserId;
import com.monetra.monetra.user.api.dto.ChangeEmailRequest;
import com.monetra.monetra.user.api.dto.ChangePasswordRequest;
import com.monetra.monetra.user.api.dto.UpdatePreferencesRequest;
import com.monetra.monetra.user.api.dto.UserResponse;
import com.monetra.monetra.user.api.mapper.UserApiMapper;
import com.monetra.monetra.user.application.port.in.ChangeEmailUseCase;
import com.monetra.monetra.user.application.port.in.ChangePasswordCommand;
import com.monetra.monetra.user.application.port.in.ChangePasswordUseCase;
import com.monetra.monetra.user.application.port.in.GetCurrentUserUseCase;
import com.monetra.monetra.user.application.port.in.UpdateUserPreferencesUseCase;
import com.monetra.monetra.user.domain.model.UserPreferences;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints of the signed-in user's own account.
 */
@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class UserController {

    private final GetCurrentUserUseCase getCurrentUserUseCase;
    private final UpdateUserPreferencesUseCase updateUserPreferencesUseCase;
    private final ChangeEmailUseCase changeEmailUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;
    private final UserApiMapper mapper;

    @GetMapping
    public UserResponse me(@CurrentUserId UserId userId) {
        return mapper.toResponse(getCurrentUserUseCase.getCurrentUser(userId));
    }

    @PutMapping("/preferences")
    public UserResponse updatePreferences(@CurrentUserId UserId userId,
                                          @Valid @RequestBody UpdatePreferencesRequest request) {
        UserPreferences preferences = new UserPreferences(request.baseCurrency(), request.language());
        return mapper.toResponse(updateUserPreferencesUseCase.updatePreferences(userId, preferences));
    }

    @PutMapping("/email")
    public UserResponse changeEmail(@CurrentUserId UserId userId,
                                    @Valid @RequestBody ChangeEmailRequest request) {
        return mapper.toResponse(changeEmailUseCase.changeEmail(userId, request.email()));
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@CurrentUserId UserId userId,
                               @Valid @RequestBody ChangePasswordRequest request) {
        changePasswordUseCase.changePassword(
                new ChangePasswordCommand(userId, request.currentPassword(), request.newPassword()));
    }
}
