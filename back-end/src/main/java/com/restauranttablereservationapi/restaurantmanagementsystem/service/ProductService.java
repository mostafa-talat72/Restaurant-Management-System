package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.PageDto;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductFormDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// DTO-only contract. List methods return rows ordered by ID ASC; filtering by
// category is a plain query, not an existence check on the category.
public interface ProductService {

    PageDto<ProductDTO> getAllProducts(Integer page, Integer size);

    PageDto<ProductDTO> getProductsByCategoryId(Long categoryId, Integer page, Integer size);

    ProductDTO getProductById(Long id);

    @Transactional(readOnly = true)
    ProductFormDTO getProductFormById(Long id);

    // Entity lookup for the order-item module; the service attaches the real row
    // to OrderItem instead of trusting a client-sent price.
    Product getProductEntityById(Long id);

    ProductFormDTO saveProduct(ProductRequestDTO requestDTO);

    List<ProductFormDTO> saveProducts(List<ProductRequestDTO> requestDTOs);

    // The id travels inside the DTO, same payload shape as the bulk update.
    ProductFormDTO updateProduct(ProductUpdateDTO updateDTO);

    List<ProductFormDTO> updateProducts(List<ProductUpdateDTO> updateDTOs);

    void deleteProduct(Long id);

    void deleteProducts(List<Long> ids);

    PageDto<ProductDTO> search(String key, Integer page, Integer size);
}
