package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Payload for POST /roles. "code" is the unique value granted to users
// (see RoleEnum: ADMIN, USER).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleRequestDTO {

    @NotBlank(message = "{role.code.required}")
    @Size(max = 50, message = "{role.code.size}")
    private String code;
}
