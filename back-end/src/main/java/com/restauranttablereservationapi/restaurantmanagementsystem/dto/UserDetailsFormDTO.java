package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Form (edit) view of a profile: localized fields keep the full language Map.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailsFormDTO {

    private Long id;

    private Long userId;

    private Map<String, String> name;

    private Integer age;

    private String phoneNumber;

    private Map<String, String> address;
}
