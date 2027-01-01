package com.stratech.site.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Indiquez votre e-mail.") String email,
        @NotBlank(message = "Indiquez votre mot de passe.") String password, String activationCode, String newPassword) {
}
