package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Payload for POST /chefs. The id is database generated, never sent by the client.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChefRequestDTO {

    @NotEmpty(message = "{chef.name.required}")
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

    @NotEmpty(message = "{chef.specialty.required}")
    @ValidLanguages
    private Map<String, @NotBlank(message = "{chef.specialty.required}")
            @Size(max = 255, message = "{chef.specialty.size}") String> specialty;
}
