package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// Payload for POST /users. The password travels in clear text here and the
// service stores the hash; the profile row owns the FK now, so it is managed
// through the UserDetails resource instead of this payload.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDTO {

    @NotBlank(message = "{user.username.required}")
    @Size(max = 100, message = "{user.username.size}")
    @Pattern(regexp = "^[A-Za-z0-9._-]{3,100}$", message = "{user.username.pattern}")
    private String username;

    @NotBlank(message = "{user.password.required}")
    @Size(max = 255, message = "{user.password.size}")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)\\S{8,255}$", message = "{user.password.pattern}")
    private String password;

}
