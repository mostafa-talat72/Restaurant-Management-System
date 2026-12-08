package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Status lookup row as returned to clients (code is the stable value; name is
// the display label). Equality is by code so duplicates coming from several
// roles collapse with Stream.distinct() (code is unique in the table).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "code")
public class OrderStatusDTO {

    private Long id;

    private String code;

    private String name;
}
