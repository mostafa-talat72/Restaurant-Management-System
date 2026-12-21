package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Form (edit) view of a contact entry: localized fields keep the full Map.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContactInfoFormDTO {

    private Long id;

    private String email;

    private Map<String, String> subject;

    private Map<String, String> message;
}
