package com.restauranttablereservationapi.restaurantmanagementsystem.model;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import com.restauranttablereservationapi.restaurantmanagementsystem.converter.LanguageConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Standalone table (no relations). The three social links are unique columns,
// so the service checks them before insert/update to answer 400 instead of
// letting ORA-00001 surface as a 500.
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "CHEF")
public class Chef {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Convert(converter = LanguageConverter.class)
    @NotEmpty(message = "{chef.name.required}")
    @ValidLanguages
    @Column(nullable = false)
    private Map<String, @NotBlank(message = "{chef.name.required}")
            @Size(max = 100, message = "{chef.name.size}") String> name;

    @Size(max = 255, message = "{chef.logoPath.size}")
    private String logoPath;

    @Size(max = 255, message = "{chef.link.size}")
    @Column(unique = true)
    private String facebookLink;

    @Size(max = 255, message = "{chef.link.size}")
    @Column(unique = true)
    private String instagramLink;

    @Size(max = 255, message = "{chef.link.size}")
    @Column(unique = true)
    private String twitterLink;

    @Convert(converter = LanguageConverter.class)
    @NotEmpty(message = "{chef.specialty.required}")
    @ValidLanguages
    @Column(nullable = false)
    private Map<String, @NotBlank(message = "{chef.specialty.required}")
            @Size(max = 255, message = "{chef.specialty.size}") String> specialty;

}
