package com.restauranttablereservationapi.restaurantmanagementsystem.model;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import com.restauranttablereservationapi.restaurantmanagementsystem.converter.LanguageConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

// A menu item. The category arrives as a flat id in the request and the service
// resolves it, so the FK stays a plain @ManyToOne here.
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "PRODUCT")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Stored as JSON text in the NAME column, e.g. {"ar":"...","en":"..."}.
    @Convert(converter = LanguageConverter.class)
    @NotEmpty(message = "{product.name.required}")
    @ValidLanguages
    @Column(nullable = false, unique = true)
    private Map<String, @NotBlank(message = "{product.name.required}")
            @Size(max = 100, message = "{product.name.size}") String> name;

    // File path/URL only; the binary is not stored in the row.
    private String image;

    // 1000, not Hibernate's default 255: real menu text ran past it (ORA-12899).
    @Convert(converter = LanguageConverter.class)
    @ValidLanguages
    @Column(length = 1000)
    private Map<String, @Size(max = 1000, message = "{product.description.size}") String> description;

    private BigDecimal price;

    // Availability of the dish (ACTIVE / INACTIVE lookup row). Required on the
    // model/DTO level; the DB column stays nullable so rows seeded before
    // statuses existed keep loading.
    @NotNull(message = "{product.status.required}")
    @ManyToOne
    @JoinColumn(name = "status_id")
    private ProductStatus status;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
}
