package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductStatusDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.ProductStatus;

import java.util.List;

// Read-only lookup contract used by the UI for the product status dropdown,
// and by the product module for attaching the status row (same shape as
// OrderStatusService).
public interface ProductStatusService {

    List<ProductStatusDTO> getAllProductStatuses();

    ProductStatusDTO getProductStatusById(Long id);

    ProductStatus getProductStatusEntityById(Long id);

    ProductStatus getProductStatusEntityByCode(String code);
}
