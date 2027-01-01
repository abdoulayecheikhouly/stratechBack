package com.stratech.site.dto;

import com.stratech.site.domain.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Le mot de passe est obligatoire à la création et facultatif ensuite (null : inchangé). */
public record UserRequest(
        @NotBlank(message = "Indiquez le nom.") @Size(max = 120) String fullName,
        @NotBlank(message = "Indiquez l'e-mail.")
        @Email(message = "Cette adresse e-mail semble incomplète.") @Size(max = 180) String email,
        @NotNull Role role,
        boolean enabled,
        @Size(min = 12, max = 72, message = "Choisissez un mot de passe de 12 à 72 caractères.") String password) {
}
