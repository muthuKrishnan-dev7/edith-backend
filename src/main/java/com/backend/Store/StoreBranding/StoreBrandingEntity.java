package com.backend.Store.StoreBranding;

import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Getter
@Setter
@Table(name = "store_branding")
public class StoreBrandingEntity {

    @Id
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    private StoreEntity store;

    // Colors
    @Column(name = "primary_color", length = 7, nullable = false)
    private String primaryColor;
    @Column(name = "secondary_color", length = 7, nullable = false)
    private String secondaryColor;
    @Column(name = "accent_color", length = 7, nullable = false)
    private String accentColor;
    @Column(name = "background_color", length = 7, nullable = false)
    private String backgroundColor;

    // Text colors
    @Column(name = "text_primary", length = 7, nullable = false)
    private String textPrimary;
    @Column(name = "text_secondary", length = 7, nullable = false)
    private String textSecondary;
    @Column(name = "text_inverse", length = 7, nullable = false)
    private String textInverse ;

    // Text styles (font keys)
    @Column(name = "font_heading", length = 30, nullable = false)
    private String fontHeading;
    @Column(name = "font_body", length = 30, nullable = false)
    private String fontBody;
    @Column(name = "font_accent", length = 30, nullable = false)
    private String fontAccent;

    // Images
    @Column(name = "logo_url")
    private String logoUrl;
    @Column(name = "favicon_url")
    private String faviconUrl;

    // SEO
    @Column(name = "meta_title", length = 70)
    private String metaTitle;
    @Column(name = "meta_description", length = 160)
    private String metaDescription;

    // Future options
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "settings", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> settings = new HashMap<>();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @PreUpdate
    void touch() {
        this.updatedAt = OffsetDateTime.now();
    }

}


//  {
//    "navbar": { "sticky": true, "showSearch": true, "variant": "centered-logo" },
//    "footer": { "showSocials": true, "showNewsletter": false },
//    "buttons": { "radius": "rounded", "style": "solid" },
//    "announcementBar": { "enabled": true, "text": "Free shipping above 999" },
//    "homepage": { "heroImages": ["https://..."], "showCategories": true },
//    "darkMode": false
//  }
