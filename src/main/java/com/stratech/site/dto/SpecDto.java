package com.stratech.site.dto;

import com.stratech.site.domain.ProductSpec;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SpecDto(
        @NotBlank(message = "Indiquez l'intitulé.") @Size(max = 80) String label,
        @NotBlank(message = "Indiquez la valeur.") @Size(max = 200) String value) {

    public static SpecDto of(ProductSpec spec) {
        return new SpecDto(spec.label(), spec.value());
    }

    public ProductSpec toDomain() {
        return new ProductSpec(label.strip(), value.strip());
    }
}
