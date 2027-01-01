package com.stratech.site.dto;

import com.stratech.site.domain.Category;
import com.stratech.site.domain.HomeCard;

/** L'adresse de la catégorie est omise si elle est masquée : le bloc mène alors à tout le catalogue. */
public record HomeCardResponse(String title, String text, String image, Long categoryId, String categorySlug) {

    public static HomeCardResponse of(HomeCard card) {
        Category category = card.getCategory();
        return new HomeCardResponse(card.getTitle(), card.getText(), card.getImage(),
                category == null ? null : category.getId(),
                category == null || !category.isPublished() ? null : category.getSlug());
    }
}
