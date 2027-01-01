package com.stratech.site.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record QuoteCreateRequest(
        @NotBlank(message = "Indiquez votre nom.") @Size(max = 120) String customerName,
        @Size(max = 160) String company,
        @NotBlank(message = "Indiquez votre e-mail.")
        @Email(message = "Cette adresse e-mail semble incomplète.") @Size(max = 180) String email,
        @Size(max = 40) String phone,
        @Size(max = 80) String topic,
        @Size(max = 4000, message = "Limitez votre message à 4 000 caractères.") String message,
        @NotNull @Size(max = 50) @Valid List<Item> items) {

    public record Item(@NotNull Long productId, @Min(1) @Max(9999) int quantity) {
    }
}
