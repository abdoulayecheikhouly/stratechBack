package com.stratech.site.dto;

import com.stratech.site.domain.Product;
import com.stratech.site.domain.enums.Availability;
import com.stratech.site.domain.enums.PublicationStatus;

import java.math.BigDecimal;
import java.util.List;

public record ProductDetail(Long id, String name, String slug, String reference, String description,
                            Long categoryId, String categoryName, String categorySlug, Availability availability,
                            PublicationStatus status, BigDecimal price, String icon, List<String> images,
                            List<SpecDto> specs, List<ProductSummary> related) {

    public static ProductDetail of(Product product, boolean showPrice, List<ProductSummary> related) {
        return new ProductDetail(product.getId(), product.getName(), product.getSlug(), product.getReference(),
                product.getDescription(), product.getCategory().getId(), product.getCategory().getName(),
                product.getCategory().getSlug(), product.getAvailability(), product.getStatus(),
                showPrice ? product.getPrice() : null, product.getIcon(), product.getImages(),
                product.getSpecs().stream().map(SpecDto::of).toList(), related);
    }
}
