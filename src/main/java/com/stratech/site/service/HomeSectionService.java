package com.stratech.site.service;

import com.stratech.site.domain.HomeCard;
import com.stratech.site.domain.SiteSettings;
import com.stratech.site.dto.HomeCardRequest;
import com.stratech.site.dto.HomeCardResponse;
import com.stratech.site.dto.HomeSectionRequest;
import com.stratech.site.dto.HomeSectionResponse;
import com.stratech.site.repository.HomeCardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class HomeSectionService {

    private final HomeCardRepository cards;
    private final SettingsService settings;
    private final CategoryService categories;

    public HomeSectionService(HomeCardRepository cards, SettingsService settings, CategoryService categories) {
        this.cards = cards;
        this.settings = settings;
        this.categories = categories;
    }

    public HomeSectionResponse get() {
        return toResponse(settings.current(), cards.findAllByOrderByPositionAsc());
    }

    /** La liste reçue remplace l'ancienne ; son ordre devient l'ordre d'affichage. */
    @Transactional
    public HomeSectionResponse update(HomeSectionRequest request) {
        SiteSettings current = settings.current();
        current.renameHomeSection(request.title().strip());
        List<HomeCard> replacement = new ArrayList<>();
        for (HomeCardRequest card : request.cards()) {
            replacement.add(new HomeCard(card.title().strip(), card.text().strip(), card.image(),
                    card.categoryId() == null ? null : categories.get(card.categoryId()), replacement.size() + 1));
        }
        cards.deleteAllInBatch();
        return toResponse(current, cards.saveAll(replacement));
    }

    private static HomeSectionResponse toResponse(SiteSettings settings, List<HomeCard> cards) {
        return new HomeSectionResponse(settings.getHomeTitle(), cards.stream().map(HomeCardResponse::of).toList());
    }
}
