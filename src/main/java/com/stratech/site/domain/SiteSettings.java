package com.stratech.site.domain;

import com.stratech.site.dto.SettingsDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** Une seule ligne, créée par la migration V2. */
@Entity
@Table(name = "site_settings")
public class SiteSettings {

    public static final Long ID = 1L;

    @Id
    private Long id;

    @Column(name = "site_name", nullable = false, length = 80)
    private String siteName;

    @Column(nullable = false, length = 120)
    private String tagline;

    @Column(nullable = false, length = 40)
    private String phone;

    @Column(nullable = false, length = 180)
    private String email;

    @Column(nullable = false, length = 300)
    private String address;

    @Column(name = "opening_hours", nullable = false, length = 200)
    private String openingHours;

    @Column(name = "accent_color", nullable = false, length = 7)
    private String accentColor;

    @Column(name = "secondary_color", nullable = false, length = 7)
    private String secondaryColor;

    @Column(name = "quote_email", nullable = false, length = 180)
    private String quoteEmail;

    @Column(name = "quote_acknowledgement", nullable = false)
    private boolean quoteAcknowledgement;

    @Column(name = "show_prices", nullable = false)
    private boolean showPrices;

    @Column(name = "seo_title", nullable = false, length = 70)
    private String seoTitle;

    @Column(name = "seo_description", nullable = false, length = 170)
    private String seoDescription;

    @Column(nullable = false)
    private boolean maintenance;

    @Column(name = "home_title", nullable = false, length = 100)
    private String homeTitle;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public void update(SettingsDto values) {
        siteName = values.siteName().strip();
        tagline = values.tagline().strip();
        phone = values.phone().strip();
        email = values.email().strip();
        address = values.address().strip();
        openingHours = values.openingHours().strip();
        accentColor = values.accentColor();
        secondaryColor = values.secondaryColor();
        quoteEmail = values.quoteEmail().strip();
        quoteAcknowledgement = values.quoteAcknowledgement();
        showPrices = values.showPrices();
        seoTitle = values.seoTitle().strip();
        seoDescription = values.seoDescription().strip();
        maintenance = values.maintenance();
        updatedAt = Instant.now();
    }

    public void renameHomeSection(String title) {
        homeTitle = title;
        updatedAt = Instant.now();
    }

    public String getHomeTitle() {
        return homeTitle;
    }

    public String getSiteName() {
        return siteName;
    }

    public String getTagline() {
        return tagline;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public String getAccentColor() {
        return accentColor;
    }

    public String getSecondaryColor() {
        return secondaryColor;
    }

    public String getQuoteEmail() {
        return quoteEmail;
    }

    public boolean isQuoteAcknowledgement() {
        return quoteAcknowledgement;
    }

    public boolean isShowPrices() {
        return showPrices;
    }

    public String getSeoTitle() {
        return seoTitle;
    }

    public String getSeoDescription() {
        return seoDescription;
    }

    public boolean isMaintenance() {
        return maintenance;
    }
}
