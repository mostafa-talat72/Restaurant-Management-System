package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Read model for a profile. The FK now lives on USER_DETAILS, so the owner is
// exposed as a plain userId instead of nesting the whole User (that would loop
// straight back into UserDTO).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailsDTO {

    private Long id;

    private Long userId;

    private String name;

    private Integer age;

    private String phoneNumber;

    private String address;
}
