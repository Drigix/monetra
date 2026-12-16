package com.monetra.monetra.user.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignInRequest(
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Size(max = 72) String password) {

    @Override
    public String toString() {
        return "SignInRequest[username=" + username + "]";
    }
}
