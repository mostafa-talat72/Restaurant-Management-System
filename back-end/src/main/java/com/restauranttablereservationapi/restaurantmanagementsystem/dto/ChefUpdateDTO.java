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

// Payload for a partial chef update. Only "id" is mandatory: a field left out of
// the JSON keeps its current value, which ChefMapper enforces with
// NullValuePropertyMappingStrategy.IGNORE.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChefUpdateDTO {

    @NotNull(message = "{chef.id.required}")
    private Long id;

    // No @NotEmpty here on purpose: "absent" means "do not change".
    @Size(min = 1, message = "{chef.name.required}")
    @ValidLanguages
    private Map<String, @NotBlank(message = "{chef.name.required}")
            @Size(max = 100, message = "{chef.name.size}") String> name;

    @Size(max = 255, message = "{chef.logoPath.size}")
    private String logoPath;

    @Size(max = 255, message = "{chef.link.size}")
    private String facebookLink;

    @Size(max = 255, message = "{chef.link.size}")
    private String instagramLink;

    @Size(max = 255, message = "{chef.link.size}")
    private String twitterLink;

    // Same rule as "name": absent means "do not change", but an empty map is rejected.
    @Size(min = 1, message = "{chef.specialty.required}")
    @ValidLanguages
    private Map<String, @NotBlank(message = "{chef.specialty.required}")
            @Size(max = 255, message = "{chef.specialty.size}") String> specialty;
}
