package com.stratech.site.dto;

import com.stratech.site.domain.SiteSettings;

import java.util.List;

/** Ce que le site public a le droit de connaître : l'adresse de réception des devis n'y figure pas. */
public record PublicSiteResponse(String siteName, String tagline, String phone, String email, String address,
                                 String openingHours, String accentColor, String secondaryColor, boolean showPrices,
                                 String seoTitle, String seoDescription, boolean maintenance,
                                 List<PageLink> menu, List<PageLink> footer, HomeSectionResponse home) {

    public static PublicSiteResponse of(SiteSettings settings, List<PageLink> menu, List<PageLink> footer,
                                        HomeSectionResponse home) {
        return new PublicSiteResponse(settings.getSiteName(), settings.getTagline(), settings.getPhone(),
                settings.getEmail(), settings.getAddress(), settings.getOpeningHours(), settings.getAccentColor(),
                settings.getSecondaryColor(), settings.isShowPrices(), settings.getSeoTitle(),
                settings.getSeoDescription(), settings.isMaintenance(), menu, footer, home);
    }
}
