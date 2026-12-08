package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ChefDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ChefRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ChefUpdateDTO;

import java.util.List;

// Single-row CRUD for the standalone chef table (no bulk endpoints in the task).
public interface ChefService {

    List<ChefDTO> getAllChefs();

    ChefDTO getChefById(Long id);

    ChefDTO saveChef(ChefRequestDTO requestDTO);

    // The id travels inside the DTO, same payload shape as the category/product update.
    ChefDTO updateChef(ChefUpdateDTO updateDTO);

    void deleteChef(Long id);
}
