package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// Partial update. Only "id" is mandatory; a null field keeps its current value.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {

    @NotNull(message = "{user.id.required}")
    private Long id;

    // No @NotBlank here on purpose: "absent" means "do not change"; @Pattern
    // skips null by itself, so only a provided value is checked.
    @Size(min = 1, max = 100, message = "{user.username.size}")
    @Pattern(regexp = "^[A-Za-z0-9._-]{3,100}$", message = "{user.username.pattern}")
    private String username;

    @Size(min = 1, max = 255, message = "{user.password.size}")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)\\S{8,255}$", message = "{user.password.pattern}")
    private String password;

}
