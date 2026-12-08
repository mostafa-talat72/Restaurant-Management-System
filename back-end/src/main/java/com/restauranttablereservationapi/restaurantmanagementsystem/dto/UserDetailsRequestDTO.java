package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Payload for POST on the profile resource. The FK moved to USER_DETAILS, so the
// owner must be named here; the service resolves it through UserService.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailsRequestDTO {

    @NotNull(message = "{userDetails.user.required}")
    private Long userId;

    private Integer age;

    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "{user.phone.invalid}")
    private String phoneNumber;

    @Size(max = 255, message = "{user.address.size}")
    private String address;
}
