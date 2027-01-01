package com.stratech.site.dto;

import com.stratech.site.domain.Category;

public record CategoryResponse(Long id, String name, String slug, String description, Long parentId,
                               int position, boolean published, long productCount) {

    public static CategoryResponse of(Category category, long productCount) {
        return new CategoryResponse(category.getId(), category.getName(), category.getSlug(),
                category.getDescription(), category.getParent() == null ? null : category.getParent().getId(),
                category.getPosition(), category.isPublished(), productCount);
    }
}
