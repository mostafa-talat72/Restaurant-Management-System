package com.restauranttablereservationapi.restaurantmanagementsystem.controller;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.AuthResponseDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.AuthService;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// Routes: POST /auth/login (200) and POST /auth/signup (201), both returning the
// issued token. These two are the only endpoints the AuthFilter skips.
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderDTO> createOrder(@Valid @RequestBody OrderRequestDTO requestDTO) {
        return ResponseEntity.ok(orderService.createOrder(requestDTO));
    }

    @GetMapping("/my-orders")
    public ResponseEntity<Page<OrderDTO>> getMyOrders(@RequestParam(defaultValue = "1") Integer page,
                                                       @RequestParam(defaultValue = "10") Integer size){
        return ResponseEntity.ok(orderService.getMyOrders(page, size));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER', 'KITCHEN', 'DELIVERY')")
    @GetMapping("/pending-orders")
    public ResponseEntity<Page<OrderDTO>> getPendingOrders(@RequestParam(defaultValue = "1") Integer page,
                                                      @RequestParam(defaultValue = "10") Integer size){
        return ResponseEntity.ok(orderService.getPendingOrders(page, size));
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER', 'KITCHEN', 'DELIVERY')")
    @GetMapping("/order-details/{id}")
    public ResponseEntity<OrderDTO> getOrderDetails(@PathVariable("id") Long id){
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

}
