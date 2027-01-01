package com.stratech.site.domain;

import com.stratech.site.domain.enums.PagePlacement;
import com.stratech.site.domain.enums.PublicationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "site_page")
public class SitePage extends AuditedEntity {

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, unique = true, length = 140)
    private String slug;

    /** Texte brut : les paragraphes sont séparés par une ligne vide. */
    @Column(nullable = false, length = 20000)
    private String content = "";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PagePlacement placement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PublicationStatus status;

    /** Page codée dans le frontend : son adresse et son contenu ne se modifient pas ici. */
    @Column(name = "built_in", nullable = false, updatable = false)
    private boolean builtIn;

    @Column(nullable = false)
    private int position;

    public void update(String title, PagePlacement placement, PublicationStatus status, int position) {
        this.title = title;
        this.placement = placement;
        this.status = status;
        this.position = position;
    }

    public void write(String slug, String content) {
        this.slug = slug;
        this.content = content;
    }

    public String getTitle() {
        return title;
    }

    public String getSlug() {
        return slug;
    }

    public String getContent() {
        return content;
    }

    public PagePlacement getPlacement() {
        return placement;
    }

    public PublicationStatus getStatus() {
        return status;
    }

    public boolean isBuiltIn() {
        return builtIn;
    }

    public int getPosition() {
        return position;
    }
}
