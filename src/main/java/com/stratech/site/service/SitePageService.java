package com.stratech.site.service;

import com.stratech.site.domain.SitePage;
import com.stratech.site.domain.enums.PagePlacement;
import com.stratech.site.domain.enums.PublicationStatus;
import com.stratech.site.dto.PageLink;
import com.stratech.site.dto.PageRequestBody;
import com.stratech.site.dto.SitePageResponse;
import com.stratech.site.exception.ConflictException;
import com.stratech.site.exception.NotFoundException;
import com.stratech.site.repository.SitePageRepository;
import com.stratech.site.util.Slugs;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class SitePageService {

    private final SitePageRepository pages;

    public SitePageService(SitePageRepository pages) {
        this.pages = pages;
    }

    public List<PageLink> links(PagePlacement placement) {
        return pages.findByPlacementAndStatusOrderByPositionAscTitleAsc(placement, PublicationStatus.PUBLISHED)
                .stream().map(PageLink::of).toList();
    }

    public SitePageResponse getPublished(String slug) {
        return pages.findBySlug(slug)
                .filter(page -> page.getStatus() == PublicationStatus.PUBLISHED && !page.isBuiltIn())
                .map(SitePageResponse::of)
                .orElseThrow(SitePageService::notFound);
    }

    public List<SitePageResponse> listAll() {
        return pages.findAllByOrderByPositionAscTitleAsc().stream().map(SitePageResponse::of).toList();
    }

    @Transactional
    public SitePageResponse create(PageRequestBody request) {
        SitePage page = new SitePage();
        apply(page, request);
        return SitePageResponse.of(pages.save(page));
    }

    @Transactional
    public SitePageResponse update(Long id, PageRequestBody request) {
        SitePage page = find(id);
        apply(page, request);
        return SitePageResponse.of(page);
    }

    @Transactional
    public void delete(Long id) {
        SitePage page = find(id);
        if (page.isBuiltIn()) {
            throw new ConflictException("Cette page fait partie du site. Retirez-la du menu plutôt que de la supprimer.");
        }
        pages.delete(page);
    }

    private void apply(SitePage page, PageRequestBody request) {
        page.update(request.title().strip(), request.placement(), request.status(), request.position());
        if (page.isBuiltIn()) {
            return;
        }
        String slug = Slugs.choose(request.slug(), page.getSlug(), request.title());
        pages.findBySlug(slug)
                .filter(other -> !Objects.equals(other.getId(), page.getId()))
                .ifPresent(other -> {
                    throw new ConflictException("Une autre page utilise déjà cette adresse.");
                });
        page.write(slug, request.content());
    }

    private SitePage find(Long id) {
        return pages.findById(id).orElseThrow(SitePageService::notFound);
    }

    private static NotFoundException notFound() {
        return new NotFoundException("Cette page n'existe pas.");
    }
}
