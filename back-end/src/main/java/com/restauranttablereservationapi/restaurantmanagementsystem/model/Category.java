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

import java.util.List;
import java.util.Map;

// Menu taxonomy. Every product points at exactly one category, so the unique
// name is what the service checks before insert/update to reject duplicates.
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "CATEGORY")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Stored as JSON text in the NAME column, e.g. {"ar":"...","en":"..."}.
    @Convert(converter = LanguageConverter.class)
    @NotEmpty(message = "{category.name.required}")
    @ValidLanguages
    @Column(nullable = false, unique = true)
    private Map<String, @NotBlank(message = "{category.name.required}")
            @Size(max = 100, message = "{category.name.size}") String> name;

    private String logo;

    private String flag;

    // Inverse side of Product.category; the service blocks deleting a category
    // that still has rows here.
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<Product> products;
}
