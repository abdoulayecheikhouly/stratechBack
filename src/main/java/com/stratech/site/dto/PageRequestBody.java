package com.stratech.site.dto;

import com.stratech.site.domain.enums.PagePlacement;
import com.stratech.site.domain.enums.PublicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record PageRequestBody(
        @NotBlank(message = "Indiquez le titre de la page.") @Size(max = 120) String title,
        @Size(max = 140) String slug,
        @NotNull @Size(max = 20000) String content,
        @NotNull PagePlacement placement,
        @NotNull PublicationStatus status,
        @PositiveOrZero int position) {
}
