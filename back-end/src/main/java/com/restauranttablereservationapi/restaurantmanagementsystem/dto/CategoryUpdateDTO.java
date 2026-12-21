package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Payload for a partial category update (single PUT or one element of a bulk
// list). Only "id" is mandatory: a field left out of the JSON keeps its current
// value, which CategoryMapper enforces with NullValuePropertyMappingStrategy.IGNORE.
// A field present but holding an invalid value is still rejected.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryUpdateDTO {

    @NotNull(message = "{category.id.required}")
    private Long id;

    // No @NotEmpty here on purpose: "absent" means "do not change".
    @Size(min = 1, message = "{category.name.required}")
    @ValidLanguages
    private Map<String, @NotBlank(message = "{category.name.required}")
            @Size(max = 100, message = "{category.name.size}") String> name;

    @Size(max = 255, message = "{category.logo.size}")
    private String logo;

    @Size(max = 255, message = "{category.flag.size}")
    private String flag;
}
