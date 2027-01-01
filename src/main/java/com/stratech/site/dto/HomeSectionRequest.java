package com.stratech.site.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record HomeSectionRequest(
        @NotBlank(message = "Indiquez le titre de la section.") @Size(max = 100) String title,
        @NotNull @Size(max = 6, message = "Six blocs au maximum.") List<@NotNull @Valid HomeCardRequest> cards) {
}
