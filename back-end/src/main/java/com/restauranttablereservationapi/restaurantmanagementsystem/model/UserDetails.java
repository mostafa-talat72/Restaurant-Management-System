package com.restauranttablereservationapi.restaurantmanagementsystem.model;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import com.restauranttablereservationapi.restaurantmanagementsystem.converter.LanguageConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Profile row attached to one User. User.userDetails owns the FK, so the "user"
// field here is the inverse side and is never written from a request.
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "USER_DETAILS")
public class UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // New column: length 1000 so the JSON text of both translations fits.
    @Convert(converter = LanguageConverter.class)
    @ValidLanguages
    @Column(length = 1000)
    private Map<String, @Size(max = 100, message = "{userDetails.name.size}") String> name;

    private Integer age;

    // Optional, but when present it must be a plain phone number (10-15 digits,
    // optional leading +). Keep this in sync with the client-side check.
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "{user.phone.invalid}")
    @Column(unique = true)
    private String phoneNumber;

    @Convert(converter = LanguageConverter.class)
    @ValidLanguages
    private Map<String, @Size(max = 255, message = "{user.address.size}") String> address;

    @OneToOne
    private User user;
}
