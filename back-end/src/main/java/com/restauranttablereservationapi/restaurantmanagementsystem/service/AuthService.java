package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.AuthResponseDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.User;

import java.util.List;

// DTO-only CRUD contract. Passwords never leave the service in a DTO; role ids
// on the request are resolved by the implementation.
public interface AuthService {

    AuthResponseDTO login(UserRequestDTO userRequestDTO);
    AuthResponseDTO signUp(UserRequestDTO userRequestDTO);
    AuthResponseDTO loginStaff(UserRequestDTO userRequestDTO);

}
