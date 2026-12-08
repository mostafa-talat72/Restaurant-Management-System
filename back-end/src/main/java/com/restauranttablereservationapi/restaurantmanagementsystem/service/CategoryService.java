package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.CategoryDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.CategoryRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.CategoryUpdateDTO;

import java.util.List;

// DTO-only contract: controllers never see entities. Bulk methods are one call
// per row, so a duplicate anywhere aborts the whole transaction.
public interface CategoryService {

    List<CategoryDTO> getAllCategories();

    CategoryDTO getCategoryById(Long id);


    CategoryDTO saveCategory(CategoryRequestDTO requestDTO);

    List<CategoryDTO> saveCategories(List<CategoryRequestDTO> requestDTOs);

    // The id travels inside the DTO, same payload shape as the bulk update.
    CategoryDTO updateCategory(CategoryUpdateDTO updateDTO);

    List<CategoryDTO> updateCategories(List<CategoryUpdateDTO> updateDTOs);

    void deleteCategory(Long id);

    void deleteCategories(List<Long> ids);
}
