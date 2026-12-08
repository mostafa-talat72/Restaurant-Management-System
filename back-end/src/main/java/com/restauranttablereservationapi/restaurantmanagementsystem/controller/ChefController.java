package com.restauranttablereservationapi.restaurantmanagementsystem.controller;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ChefDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ChefRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ChefUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.ChefService;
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

// Routes: GET /chefs, GET /chefs/{id}, POST /chefs (201), PUT /chefs,
// DELETE /chefs?id= (204). Delete uses a query parameter for consistency with
// the other controllers.
@Validated
@RestController
@RequestMapping("/chefs")
@RequiredArgsConstructor
public class ChefController {

    private final ChefService chefService;

    @GetMapping
    public ResponseEntity<List<ChefDTO>> getAllChefs() {
        return ResponseEntity.ok(chefService.getAllChefs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChefDTO> getChefById(@PathVariable Long id) {
        return ResponseEntity.ok(chefService.getChefById(id));
    }

    @PostMapping
    public ResponseEntity<ChefDTO> saveChef(@Valid @RequestBody ChefRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(chefService.saveChef(requestDTO));
    }

    @PutMapping
    public ResponseEntity<ChefDTO> updateChef(@Valid @RequestBody ChefUpdateDTO updateDTO) {
        return ResponseEntity.ok(chefService.updateChef(updateDTO));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteChef(@RequestParam Long id) {
        chefService.deleteChef(id);
        return ResponseEntity.noContent().build();
    }
}
