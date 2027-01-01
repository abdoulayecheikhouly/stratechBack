package com.stratech.site.dto;

import com.stratech.site.domain.SiteSettings;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SettingsDto(
        @NotBlank(message = "Indiquez le nom du site.") @Size(max = 80) String siteName,
        @NotNull @Size(max = 120) String tagline,
        @NotNull @Size(max = 40) String phone,
        @NotNull @Email(message = "Cette adresse e-mail semble incomplète.") @Size(max = 180) String email,
        @NotNull @Size(max = 300) String address,
        @NotNull @Size(max = 200) String openingHours,
        @NotNull @Pattern(regexp = "#[0-9A-Fa-f]{6}", message = "Utilisez une couleur comme #DB9A55.") String accentColor,
        @NotNull @Pattern(regexp = "#[0-9A-Fa-f]{6}", message = "Utilisez une couleur comme #2C4C5D.") String secondaryColor,
        @NotNull @Email(message = "Cette adresse e-mail semble incomplète.") @Size(max = 180) String quoteEmail,
        boolean quoteAcknowledgement,
        boolean showPrices,
        @NotNull @Size(max = 70) String seoTitle,
        @NotNull @Size(max = 170) String seoDescription,
        boolean maintenance) {

    public static SettingsDto of(SiteSettings settings) {
        return new SettingsDto(settings.getSiteName(), settings.getTagline(), settings.getPhone(), settings.getEmail(),
                settings.getAddress(), settings.getOpeningHours(), settings.getAccentColor(),
                settings.getSecondaryColor(), settings.getQuoteEmail(), settings.isQuoteAcknowledgement(),
                settings.isShowPrices(), settings.getSeoTitle(), settings.getSeoDescription(),
                settings.isMaintenance());
    }
}
