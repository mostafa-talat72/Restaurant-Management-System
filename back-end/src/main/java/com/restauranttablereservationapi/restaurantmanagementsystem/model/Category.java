package com.restauranttablereservationapi.restaurantmanagementsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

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

    @NotBlank(message = "{category.name.required}")
    @Column(nullable = false, unique = true)
    private String name;

    private String logo;

    private String flag;

    // Inverse side of Product.category; the service blocks deleting a category
    // that still has rows here.
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<Product> products;
}
