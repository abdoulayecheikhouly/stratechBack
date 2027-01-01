package com.stratech.site.repository;

import com.stratech.site.domain.Product;
import com.stratech.site.domain.enums.Availability;
import com.stratech.site.domain.enums.PublicationStatus;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    /** Chaque critère absent (null ou vide) est simplement ignoré. */
    public static Specification<Product> matching(String term, String categorySlug, Availability availability,
                                                  PublicationStatus status) {
        List<Specification<Product>> criteria = new ArrayList<>();
        if (term != null && !term.isBlank()) {
            String pattern = "%" + term.strip().toLowerCase(Locale.ROOT)
                    .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
            criteria.add((root, query, builder) -> builder.or(
                    builder.like(builder.lower(root.get("name")), pattern, '\\'),
                    builder.like(builder.lower(root.get("reference")), pattern, '\\')));
        }
        if (categorySlug != null && !categorySlug.isBlank()) {
            criteria.add((root, query, builder) -> builder.equal(root.get("category").get("slug"), categorySlug));
        }
        if (availability != null) {
            criteria.add((root, query, builder) -> builder.equal(root.get("availability"), availability));
        }
        if (status != null) {
            criteria.add((root, query, builder) -> builder.equal(root.get("status"), status));
        }
        return Specification.allOf(criteria);
    }

    public static Specification<Product> inPublishedCategory() {
        return (root, query, builder) -> builder.isTrue(root.get("category").get("published"));
    }
}
