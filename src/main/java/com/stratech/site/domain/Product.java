package com.stratech.site.domain;

import com.stratech.site.domain.enums.Availability;
import com.stratech.site.domain.enums.PublicationStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "product")
public class Product extends AuditedEntity {

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, unique = true, length = 180)
    private String slug;

    @Column(length = 60)
    private String reference;

    @Column(nullable = false, length = 4000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Availability availability;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PublicationStatus status;

    @Column(precision = 14, scale = 2)
    private BigDecimal price;

    /** Illustration affichée tant que le produit n'a pas de photo. */
    @Column(nullable = false, length = 30)
    private String icon;

    @ElementCollection
    @CollectionTable(name = "product_image", joinColumns = @JoinColumn(name = "product_id"))
    @OrderColumn(name = "position")
    @Column(name = "url", nullable = false, length = 300)
    private List<String> images = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "product_spec", joinColumns = @JoinColumn(name = "product_id"))
    @OrderColumn(name = "position")
    private List<ProductSpec> specs = new ArrayList<>();

    public void describe(String name, String slug, String reference, String description, Category category, String icon) {
        this.name = name;
        this.slug = slug;
        this.reference = reference;
        this.description = description;
        this.category = category;
        this.icon = icon;
    }

    public void publish(PublicationStatus status, Availability availability, BigDecimal price) {
        this.status = status;
        this.availability = availability;
        this.price = price;
    }

    public void replaceDetails(List<String> images, List<ProductSpec> specs) {
        this.images.clear();
        this.images.addAll(images);
        this.specs.clear();
        this.specs.addAll(specs);
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public String getReference() {
        return reference;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public Availability getAvailability() {
        return availability;
    }

    public PublicationStatus getStatus() {
        return status;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getIcon() {
        return icon;
    }

    public List<String> getImages() {
        return List.copyOf(images);
    }

    public List<ProductSpec> getSpecs() {
        return List.copyOf(specs);
    }
}
