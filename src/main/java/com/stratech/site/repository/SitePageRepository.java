package com.stratech.site.repository;

import com.stratech.site.domain.SitePage;
import com.stratech.site.domain.enums.PagePlacement;
import com.stratech.site.domain.enums.PublicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SitePageRepository extends JpaRepository<SitePage, Long> {

    List<SitePage> findAllByOrderByPositionAscTitleAsc();

    List<SitePage> findByPlacementAndStatusOrderByPositionAscTitleAsc(PagePlacement placement, PublicationStatus status);

    Optional<SitePage> findBySlug(String slug);
}
