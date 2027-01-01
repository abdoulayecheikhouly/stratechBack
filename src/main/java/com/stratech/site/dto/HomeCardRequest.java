package com.stratech.site.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record HomeCardRequest(
        @NotBlank(message = "Indiquez le titre du bloc.") @Size(max = 80) String title,
        @NotNull @Size(max = 200) String text,
        @Pattern(regexp = "/(media|accueil)/[a-z0-9-]+\\.(jpg|png|webp)", message = "Envoyez l'image depuis ce formulaire.")
        String image,
        Long categoryId) {
}
