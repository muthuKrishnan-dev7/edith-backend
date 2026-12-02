package com.backend.Media;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
@Table(name = "store_media")
public class StoreMediaEntity {

    @Id
    @GeneratedValue
    private Long id;

    private Long storeId;

    @Enumerated(EnumType.STRING)
    private MediaType mediaType;       // IMAGE, VIDEO

    @Enumerated(EnumType.STRING)
    private MediaPlacement placement;  // LOGO, BANNER, ABOUT_BANNER, CATEGORY...

    private String title;
    private String url;                // Cloudinary / S3 / YouTube link
    private String publicId;           // needed to delete the file later // If Cloudinary
    private Integer sortOrder;

    private Boolean active = true;

}
