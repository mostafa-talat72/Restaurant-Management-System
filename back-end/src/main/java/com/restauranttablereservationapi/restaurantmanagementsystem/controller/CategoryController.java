package com.restauranttablereservationapi.restaurantmanagementsystem.controller;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.CategoryDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.CategoryRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.CategoryUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Routes: GET /categories, GET /categories/{id}, POST /categories (+ /bulk),
// PUT /categories (+ /bulk), DELETE /categories?id= (+ /bulk). Deletes take the
// ids as query parameters because bodies on DELETE are unreliable across clients.
@Validated
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<CategoryDTO>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> getCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }

    @PostMapping
    public ResponseEntity<CategoryDTO> saveCategory(@Valid @RequestBody CategoryRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.saveCategory(requestDTO));
    }

    // @Valid on a List body does not cascade; the annotation sits on the element type.
    @PostMapping("/bulk")
    public ResponseEntity<List<CategoryDTO>> saveCategories(
            @RequestBody List<@Valid CategoryRequestDTO> requestDTOs) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.saveCategories(requestDTOs));
    }

    @PutMapping
    public ResponseEntity<CategoryDTO> updateCategory(@Valid @RequestBody CategoryUpdateDTO updateDTO) {
        return ResponseEntity.ok(categoryService.updateCategory(updateDTO));
    }

    @PutMapping("/bulk")
    public ResponseEntity<List<CategoryDTO>> updateCategories(
            @RequestBody List<@Valid CategoryUpdateDTO> updateDTOs) {
        return ResponseEntity.ok(categoryService.updateCategories(updateDTOs));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteCategory(@RequestParam Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/bulk")
    public ResponseEntity<Void> deleteCategories(@RequestParam List<Long> ids) {
        categoryService.deleteCategories(ids);
        return ResponseEntity.noContent().build();
    }
}
