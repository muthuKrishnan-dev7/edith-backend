package com.backend.Store.StoreProfile;

import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Getter @Setter
@Table(name = "store_profile")
public class StoreProfileEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    private StoreEntity store;

    @Column(name = "short_description", length = 200)
    private String shortDescription;
    @Column(name = "about_description", columnDefinition = "TEXT")
    private String aboutDescription;

    @Column(name = "contact_email", length = 150)
    private String contactEmail;
    @Column(name = "phone_country_code")
    private String phoneCountryCode; // Add value later and add it onto storeConfig
    @Column(name = "contact_phone", length = 30)
    private String contactPhone;
    @Column(name = "whatsapp_number", length = 30)
    private String whatsappNumber;

    @Column(name = "instagram_url", columnDefinition = "TEXT")
    private String instagramUrl;
    @Column(name = "facebook_url", columnDefinition = "TEXT")
    private String facebookUrl;
    @Column(name = "x_url", columnDefinition = "TEXT")
    private String xUrl;
    @Column(name = "youtube_url", columnDefinition = "TEXT")
    private String youtubeUrl;

    @Column(name = "location_url")
    private String locationUrl;

    @Column(name = "address_line", length = 255)
    private String addressLine;
    @Column(name = "city", length = 80)
    private String city;
    @Column(name = "district", length = 80)
    private String district;
    @Column(name = "state", length = 80)
    private String state;
    @Column(name = "pincode", length = 15)
    private String pincode;
    @Column(name = "country", length = 80)
    private String country;

    private String supportDays;     // MON-SAT
    private String supportHours;    // 6am - 6pm

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @PreUpdate
    void touch() {
        this.updatedAt = OffsetDateTime.now();
    }

}