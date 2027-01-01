package com.stratech.site.web;

import com.stratech.site.domain.enums.PagePlacement;
import com.stratech.site.dto.PublicSiteResponse;
import com.stratech.site.service.HomeSectionService;
import com.stratech.site.service.SettingsService;
import com.stratech.site.service.SitePageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Premier appel du frontend : réglages publics et navigation en une seule requête. */
@RestController
@RequestMapping("/api/v1/site")
public class SiteController {

    private final SettingsService settings;
    private final SitePageService pages;
    private final HomeSectionService home;

    public SiteController(SettingsService settings, SitePageService pages, HomeSectionService home) {
        this.settings = settings;
        this.pages = pages;
        this.home = home;
    }

    @GetMapping
    PublicSiteResponse get() {
        return PublicSiteResponse.of(settings.current(), pages.links(PagePlacement.MENU),
                pages.links(PagePlacement.FOOTER), home.get());
    }
}
