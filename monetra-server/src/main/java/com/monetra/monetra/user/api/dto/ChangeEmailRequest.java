package com.monetra.monetra.user.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * @param email new e-mail; null or empty removes it
 */
public record ChangeEmailRequest(@Email @Size(max = 254) String email) {
}
