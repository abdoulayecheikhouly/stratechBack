package com.stratech.site.dto;

import com.stratech.site.domain.enums.Availability;
import com.stratech.site.domain.enums.PublicationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record ProductRequest(
        @NotBlank(message = "Indiquez le nom du produit.") @Size(max = 160) String name,
        @Size(max = 180) String slug,
        @Size(max = 60) String reference,
        @NotNull @Size(max = 4000) String description,
        @NotNull(message = "Choisissez une catégorie.") Long categoryId,
        @NotNull Availability availability,
        @NotNull PublicationStatus status,
        @PositiveOrZero(message = "Le prix ne peut pas être négatif.") BigDecimal price,
        @NotBlank @Size(max = 30) String icon,
        @NotNull @Size(max = 8, message = "Huit photos au maximum.")
        List<@NotNull @Pattern(regexp = "/media/[a-z0-9-]+\\.(jpg|png|webp)") String> images,
        @NotNull @Size(max = 30) @Valid List<SpecDto> specs) {
}
