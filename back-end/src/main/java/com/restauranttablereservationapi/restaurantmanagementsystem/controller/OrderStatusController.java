package com.restauranttablereservationapi.restaurantmanagementsystem.controller;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ChefDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ChefRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ChefUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderStatusDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.OrderStatus;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.ChefService;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.OrderStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Routes: GET /chefs, GET /chefs/{id}, POST /chefs (201), PUT /chefs,
// DELETE /chefs?id= (204). Delete uses a query parameter for consistency with
// the other controllers.
@Validated
@RestController
@RequestMapping("/order-status")
@RequiredArgsConstructor
public class OrderStatusController {

    private final OrderStatusService orderStatusService;

    @GetMapping("/order-status-of-user")
    public ResponseEntity<List<OrderStatusDTO>> getOrderStatusOfUser() {
        return ResponseEntity.ok(orderStatusService.getOrderStatusOfUser());
    }

}
