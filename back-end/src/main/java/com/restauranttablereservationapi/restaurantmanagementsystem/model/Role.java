package com.restauranttablereservationapi.restaurantmanagementsystem.model;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import com.restauranttablereservationapi.restaurantmanagementsystem.converter.LanguageConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

// Permission row. "code" is the value stored on the user side (see RoleEnum);
// it is unique so the service can reject duplicates before insert.
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "ROLE")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{role.code.required}")
    @Size(max = 50, message = "{role.code.size}")
    @Column(nullable = false, unique = true)
    private String code;

    @Convert(converter = LanguageConverter.class)
    @ValidLanguages
    private Map<String, @Size(max = 100, message = "{role.name.size}") String> name;

    @ManyToMany(mappedBy = "roles")
    private List<User> users;

    @ManyToMany(mappedBy = "roles")
    private List<OrderStatus> orderStatuses;
}
