package com.restauranttablereservationapi.restaurantmanagementsystem.helper;

import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Category;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.ProductStatus;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.CategoryRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.ProductRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.ProductStatusRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Cross-service lookups shared by the category and product services. It depends
// on repos only, so the bean graph stays acyclic (no service -> service calls).
@Component
@RequiredArgsConstructor
public class RestaurantHelper {
    private final CategoryRepo categoryRepo;
    private final ProductRepo productRepo;
    private final ProductStatusRepo productStatusRepo;
    private final MessageResolver messageResolver;

    public boolean hasProductsByCategoryId(Long categoryId) {
        return productRepo.existsByCategoryId(categoryId);
    }


    // Throws 404 when the client sends a categoryId that does not exist; this is
    // what turns a bad FK into a readable error instead of ORA-02291.
    public Category getCategoryEntityById(Long id) {
        return categoryRepo.findById(id).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve(  "product.category.not.found"
                                ,id)
                )
        );
    }

    // Same rule for the product status: an unknown id becomes a readable 404
    // instead of ORA-02291 surfacing as a 500.
    public ProductStatus getProductStatusEntityById(Long id) {
        return productStatusRepo.findById(id).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve("productStatus.not.found", id)
                )
        );
    }
}
