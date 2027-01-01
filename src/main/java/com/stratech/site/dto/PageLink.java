package com.stratech.site.dto;

import com.stratech.site.domain.SitePage;

public record PageLink(String title, String slug, boolean builtIn) {

    public static PageLink of(SitePage page) {
        return new PageLink(page.getTitle(), page.getSlug(), page.isBuiltIn());
    }
}
