package com.restauranttablereservationapi.restaurantmanagementsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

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

    @NotBlank(message = "{product.name.required}")
    @Column(nullable = false, unique = true)
    private String name;

    // File path/URL only; the binary is not stored in the row.
    private String image;

    // 1000, not Hibernate's default 255: real menu text ran past it (ORA-12899).
    @Column(length = 1000)
    private String description;

    private BigDecimal price;

    // Nullable FK; an unknown id is rejected by the service, not by the DB.
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
}
