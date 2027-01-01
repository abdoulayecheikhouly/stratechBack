package com.stratech.site.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Bloc illustré de la page d'accueil. */
@Entity
@Table(name = "home_card")
public class HomeCard extends AuditedEntity {

    @Column(nullable = false, length = 80)
    private String title;

    @Column(nullable = false, length = 200)
    private String text;

    @Column(length = 200)
    private String image;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false)
    private int position;

    protected HomeCard() {
    }

    public HomeCard(String title, String text, String image, Category category, int position) {
        this.title = title;
        this.text = text;
        this.image = image;
        this.category = category;
        this.position = position;
    }

    public String getTitle() {
        return title;
    }

    public String getText() {
        return text;
    }

    public String getImage() {
        return image;
    }

    public Category getCategory() {
        return category;
    }

    public int getPosition() {
        return position;
    }
}
