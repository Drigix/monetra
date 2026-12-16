package com.monetra.monetra.user.application.port.in;

import com.monetra.monetra.shared.domain.model.UserId;

public record ChangePasswordCommand(UserId userId, String currentPassword, String newPassword) {

    @Override
    public String toString() {
        return "ChangePasswordCommand[userId=" + userId + "]";
    }
}
