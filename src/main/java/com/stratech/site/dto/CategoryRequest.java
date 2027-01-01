package com.stratech.site.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Indiquez le nom de la catégorie.") @Size(max = 120) String name,
        @Size(max = 140) String slug,
        @Size(max = 500) String description,
        Long parentId,
        @PositiveOrZero int position,
        boolean published) {
}
