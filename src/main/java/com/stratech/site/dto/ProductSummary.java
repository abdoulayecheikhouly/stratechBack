package com.stratech.site.dto;

import com.stratech.site.domain.Product;
import com.stratech.site.domain.enums.Availability;
import com.stratech.site.domain.enums.PublicationStatus;

import java.math.BigDecimal;

public record ProductSummary(Long id, String name, String slug, String reference, String categoryName,
                             String categorySlug, Availability availability, PublicationStatus status,
                             BigDecimal price, String icon, String image) {

    public static ProductSummary of(Product product, boolean showPrice) {
        return new ProductSummary(product.getId(), product.getName(), product.getSlug(), product.getReference(),
                product.getCategory().getName(), product.getCategory().getSlug(), product.getAvailability(),
                product.getStatus(), showPrice ? product.getPrice() : null, product.getIcon(),
                product.getImages().isEmpty() ? null : product.getImages().getFirst());
    }
}
