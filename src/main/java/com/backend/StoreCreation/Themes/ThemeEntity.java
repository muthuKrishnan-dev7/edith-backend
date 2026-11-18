package com.backend.StoreCreation.Themes;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "store_themes")
public class ThemeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String themeCode;  // Auto generate code
    private String themeName;  // name like : boutique-theme1 / boutique-theme2

    private Boolean active;

}
