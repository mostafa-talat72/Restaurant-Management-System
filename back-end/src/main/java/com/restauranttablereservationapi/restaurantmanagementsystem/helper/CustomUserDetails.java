package com.restauranttablereservationapi.restaurantmanagementsystem.helper;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDTO;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

// Adapts the authenticated UserDTO for Spring Security. Built by hand in AuthFilter,
// so it needs no @Autowired constructor.
public class CustomUserDetails implements UserDetails {

    private final UserDTO userDTO;

    public CustomUserDetails(UserDTO userDTO) {
        this.userDTO = userDTO;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (userDTO.getRoles() == null) {
            return List.of();
        }

        return userDTO.getRoles().stream()
                .map(roleDTO -> new SimpleGrantedAuthority("ROLE_" + roleDTO.getCode()))
                .collect(Collectors.toSet());
    }

    @Override
    public @Nullable String getPassword() {
        return userDTO.getPassword();
    }

    @Override
    public String getUsername() {
        return userDTO.getUsername();
    }
}
