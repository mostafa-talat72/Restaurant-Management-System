package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Partial update. Only "id" is mandatory; a null field keeps its current value.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailsUpdateDTO {

    @NotNull(message = "{userDetails.id.required}")
    private Long id;

    @ValidLanguages
    private Map<String, @Size(max = 100, message = "{userDetails.name.size}") String> name;

    private Integer age;

    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "{user.phone.invalid}")
    private String phoneNumber;

    @ValidLanguages
    private Map<String, @Size(max = 255, message = "{user.address.size}") String> address;
}
