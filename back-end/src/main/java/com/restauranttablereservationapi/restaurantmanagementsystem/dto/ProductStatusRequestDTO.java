package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Payload for POST /product-status. "code" is the stable value stored on the
// product side (see ProductStatusSeeder: ACTIVE, INACTIVE).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductStatusRequestDTO {

    @NotBlank(message = "{productStatus.code.required}")
    @Size(max = 50, message = "{productStatus.code.size}")
    private String code;

    @ValidLanguages
    private Map<String, @Size(max = 100, message = "{productStatus.name.size}") String> name;
}
