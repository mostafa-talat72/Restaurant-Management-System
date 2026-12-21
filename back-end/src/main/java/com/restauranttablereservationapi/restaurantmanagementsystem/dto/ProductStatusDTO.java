package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Status lookup row as returned to clients (code is the stable value; name is
// the display label, already picked in the request language by the mapper).
// Equality is by code so duplicates collapse with Stream.distinct().
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "code")
public class ProductStatusDTO {

    private Long id;

    private String code;

    private String name;
}
