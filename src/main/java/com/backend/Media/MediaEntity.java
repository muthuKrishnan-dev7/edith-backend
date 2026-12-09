package com.backend.Media;

import com.backend.Media.Enums.MediaPlacement;
import com.backend.Media.Enums.MediaType;
import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
@Table(name = "store_media",
        uniqueConstraints = @UniqueConstraint(columnNames = {"store_id", "placement", "sort_order"}))
public class MediaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "storeId", nullable = false)
    private StoreEntity store;

    @Enumerated(EnumType.STRING)
    private MediaType mediaType;       // IMAGE, VIDEO

    @Enumerated(EnumType.STRING)
    private MediaPlacement placement;  // LOGO, BANNER, ABOUT_BANNER, CATEGORY...

    private String title;
    private String url;                // Cloudinary / S3 / YouTube link
    private String publicId;           // needed to delete the file later // If Cloudinary
    @Column(nullable = false)
    private Integer sortOrder;

    private Boolean active = true;

}
