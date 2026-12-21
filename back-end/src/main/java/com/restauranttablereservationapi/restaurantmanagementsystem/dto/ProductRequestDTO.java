package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

// Payload for POST/PUT /products. The category arrives as a plain id and the
// service resolves it, same as the reservation task did with tableId.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequestDTO {

    @NotEmpty(message = "{product.name.required}")
    @ValidLanguages
    private Map<String, @NotBlank(message = "{product.name.required}")
            @Size(max = 100, message = "{product.name.size}") String> name;

    @Size(max = 255, message = "{product.imagePath.size}")
    private String image;

    @ValidLanguages
    private Map<String, @Size(max = 1000, message = "{product.description.size}") String> description;

    @NotNull(message = "{product.price.required}")
    @Positive(message = "{product.price.positive}")
    @Digits(integer = 8, fraction = 2, message = "{product.price.digits}")
    private BigDecimal price;

    @NotNull(message = "{product.category.required}")
    private Long categoryId;

    // Optional on purpose: when absent the service assigns the default status.
    private Long statusId;
}
