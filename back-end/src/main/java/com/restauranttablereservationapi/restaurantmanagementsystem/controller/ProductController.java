package com.restauranttablereservationapi.restaurantmanagementsystem.controller;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.PageDto;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductFormDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.query.Param;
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

// Routes: GET /products, GET /products/category/{categoryId}, GET /products/{id},
// POST /products (+ /bulk), PUT /products (+ /bulk), DELETE /products?id= (+ /bulk).
@Validated
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<PageDto<ProductDTO>> getAllProducts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return ResponseEntity.ok(productService.getAllProducts( page, size));
    }

    // Declared before /{id} so "category" is never read as a product id.
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<PageDto<ProductDTO>> getProductsByCategoryId(@PathVariable Long categoryId,
                                                                    @RequestParam(defaultValue = "1") Integer page,
                                                                    @RequestParam(defaultValue = "10") Integer size) {
        return ResponseEntity.ok(productService.getProductsByCategoryId(categoryId, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/update/{id}")
    public ResponseEntity<ProductFormDTO> getProductFormById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductFormById(id));
    }

    @PostMapping
    public ResponseEntity<ProductFormDTO> saveProduct(@Valid @RequestBody ProductRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.saveProduct(request));
    }

    // @Valid on a List body does not cascade; the annotation sits on the element type.
    @PostMapping("/bulk")
    public ResponseEntity<List<ProductFormDTO>> saveProducts(
            @RequestBody List<@Valid ProductRequestDTO> request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.saveProducts(request));
    }

    @PutMapping
    public ResponseEntity<ProductFormDTO> updateProduct(@Valid @RequestBody ProductUpdateDTO request) {
        return ResponseEntity.ok(productService.updateProduct(request));
    }

    @PutMapping("/bulk")
    public ResponseEntity<List<ProductFormDTO>> updateProducts(
            @RequestBody List<@Valid ProductUpdateDTO> request) {
        return ResponseEntity.ok(productService.updateProducts(request));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteProduct(@RequestParam Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/bulk")
    public ResponseEntity<Void> deleteProducts(@RequestParam List<Long> ids) {
        productService.deleteProducts(ids);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<PageDto<ProductDTO>> search(@RequestParam String key,
                                                   @RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer size) {
        return ResponseEntity.ok(productService.search(key, page, size));
    }
}
