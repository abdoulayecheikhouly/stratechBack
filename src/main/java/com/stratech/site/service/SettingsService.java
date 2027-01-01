package com.stratech.site.service;

import com.stratech.site.domain.SiteSettings;
import com.stratech.site.dto.SettingsDto;
import com.stratech.site.repository.SiteSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SettingsService {

    private final SiteSettingsRepository settings;

    public SettingsService(SiteSettingsRepository settings) {
        this.settings = settings;
    }

    public SiteSettings current() {
        return settings.findById(SiteSettings.ID)
                .orElseThrow(() -> new IllegalStateException("Réglages absents : vérifiez la migration V2."));
    }

    public SettingsDto get() {
        return SettingsDto.of(current());
    }

    @Transactional
    public SettingsDto update(SettingsDto values) {
        SiteSettings current = current();
        current.update(values);
        return SettingsDto.of(current);
    }
}
