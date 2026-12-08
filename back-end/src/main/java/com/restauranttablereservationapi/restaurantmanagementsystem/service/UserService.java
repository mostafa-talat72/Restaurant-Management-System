package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.User;

import java.util.List;

// DTO-only CRUD contract. Passwords never leave the service in a DTO; role ids
// on the request are resolved by the implementation.
public interface UserService {

    List<UserDTO> getAllUsers();

    UserDTO getUserById(Long id);

    User getUserEntityById(Long id);

    UserDTO getUserByUsername(String username);

    User getUserEntityByUsername(String username);

    UserDTO saveUser(UserRequestDTO requestDTO);

    UserDTO updateUser(UserUpdateDTO updateDTO);

    void deleteUser(Long id);
}
