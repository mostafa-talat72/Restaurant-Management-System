package com.restauranttablereservationapi.restaurantmanagementsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    @NotBlank(message = "{chef.name.required}")
    @Size(max = 100, message = "{chef.name.size}")
    @Column(nullable = false)
    private String name;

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

    @NotBlank(message = "{chef.specialty.required}")
    @Size(max = 255, message = "{chef.specialty.size}")
    @Column(nullable = false)
    private String specialty;

}
