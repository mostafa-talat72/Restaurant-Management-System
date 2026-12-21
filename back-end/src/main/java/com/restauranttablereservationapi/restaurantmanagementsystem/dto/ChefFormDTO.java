package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Form (edit) view of a chef: localized fields keep the full language Map.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChefFormDTO {

    private Long id;

    private Map<String, String> name;

    private String logoPath;

    private String facebookLink;

    private String instagramLink;

    private String twitterLink;

    private Map<String, String> specialty;
}
