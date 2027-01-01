package com.stratech.site.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "category")
public class Category extends AuditedEntity {

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 140)
    private String slug;

    @Column(length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false)
    private boolean published;

    public void update(String name, String slug, String description, Category parent, int position, boolean published) {
        this.name = name;
        this.slug = slug;
        this.description = description;
        this.parent = parent;
        this.position = position;
        this.published = published;
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public String getDescription() {
        return description;
    }

    public Category getParent() {
        return parent;
    }

    public int getPosition() {
        return position;
    }

    public boolean isPublished() {
        return published;
    }
}
