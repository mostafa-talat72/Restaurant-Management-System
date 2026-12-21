package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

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

    // Null means "keep the current name"; an empty map is still rejected.
    @Size(min = 1, message = "{product.name.required}")
    @ValidLanguages
    private Map<String, @NotBlank(message = "{product.name.required}")
            @Size(max = 100, message = "{product.name.size}") String> name;

    @Size(max = 255, message = "{product.imagePath.size}")
    private String image;

    // Null means "keep the current description".
    @ValidLanguages
    private Map<String, @Size(max = 1000, message = "{product.description.size}") String> description;

    @Positive(message = "{product.price.positive}")
    @Digits(integer = 8, fraction = 2, message = "{product.price.digits}")
    private BigDecimal price;

    // Null means "keep the current category"; otherwise the service resolves it.
    private Long categoryId;

    // Null means "keep the current status"; otherwise the service resolves it.
    private Long statusId;
}
