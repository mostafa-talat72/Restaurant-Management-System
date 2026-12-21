package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Partial update. Only "id" is mandatory; a null code keeps the current value.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleUpdateDTO {

    @NotNull(message = "{role.id.required}")
    private Long id;

    @Size(min = 1, max = 50, message = "{role.code.size}")
    private String code;

    @ValidLanguages
    private Map<String, @Size(max = 100, message = "{role.name.size}") String> name;
}
