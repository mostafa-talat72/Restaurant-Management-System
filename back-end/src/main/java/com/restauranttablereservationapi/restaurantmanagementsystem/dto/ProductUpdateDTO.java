package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

// Payload for a partial product update (single PUT or one element of a bulk
// list). Only "id" is mandatory; every other field keeps its current value when
// absent, so a missing "categoryId" means the category must not be re-resolved.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductUpdateDTO {

    @NotNull(message = "{product.id.required}")
    private Long id;

    @Size(min = 1, max = 100, message = "{product.name.size}")
    private String name;

    @Size(max = 255, message = "{product.imagePath.size}")
    private String image;

    @Size(max = 1000, message = "{product.description.size}")
    private String description;

    @Positive(message = "{product.price.positive}")
    @Digits(integer = 8, fraction = 2, message = "{product.price.digits}")
    private BigDecimal price;

    // Null means "keep the current category"; otherwise the service resolves it.
    private Long categoryId;
}
