package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDetailsDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDetailsRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDetailsUpdateDTO;

import java.util.List;

// DTO-only CRUD contract for the profile rows. Note the name clash with Spring
// Security's org.springframework.security.core.userdetails.UserDetailsService:
// keep imports explicit once authentication is wired.
public interface UserDetailsService {

    UserDetailsDTO getUserDetailsById(Long id);

    UserDetailsDTO saveUserDetails(UserDetailsRequestDTO requestDTO);

    UserDetailsDTO updateUserDetails(UserDetailsUpdateDTO updateDTO);

    void deleteUserDetails(Long id);
}
