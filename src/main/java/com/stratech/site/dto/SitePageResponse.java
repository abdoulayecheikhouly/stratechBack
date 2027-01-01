package com.stratech.site.dto;

import com.stratech.site.domain.SitePage;
import com.stratech.site.domain.enums.PagePlacement;
import com.stratech.site.domain.enums.PublicationStatus;

import java.time.Instant;

public record SitePageResponse(Long id, String title, String slug, String content, PagePlacement placement,
                               PublicationStatus status, boolean builtIn, int position, Instant updatedAt) {

    public static SitePageResponse of(SitePage page) {
        return new SitePageResponse(page.getId(), page.getTitle(), page.getSlug(), page.getContent(),
                page.getPlacement(), page.getStatus(), page.isBuiltIn(), page.getPosition(), page.getUpdatedAt());
    }
}
