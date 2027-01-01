package com.stratech.site.web;

import com.stratech.site.dto.SitePageResponse;
import com.stratech.site.service.SitePageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pages")
public class PageController {

    private final SitePageService service;

    public PageController(SitePageService service) {
        this.service = service;
    }

    @GetMapping("/{slug}")
    SitePageResponse get(@PathVariable String slug) {
        return service.getPublished(slug);
    }
}
