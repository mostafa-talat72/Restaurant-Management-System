package com.restauranttablereservationapi.restaurantmanagementsystem.controller;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductStatusDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.ProductStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Lookup endpoints for product statuses (dropdown data). The names are
// resolved to the request language by ProductStatusMapper.
@RestController
@RequestMapping("/product-status")
@RequiredArgsConstructor
public class ProductStatusController {

    private final ProductStatusService productStatusService;

    @GetMapping
    public ResponseEntity<List<ProductStatusDTO>> getAllProductStatuses() {
        return ResponseEntity.ok(productStatusService.getAllProductStatuses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductStatusDTO> getProductStatusById(@PathVariable Long id) {
        return ResponseEntity.ok(productStatusService.getProductStatusById(id));
    }
}
