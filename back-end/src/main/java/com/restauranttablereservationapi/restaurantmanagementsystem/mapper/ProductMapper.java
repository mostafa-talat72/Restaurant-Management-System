package com.restauranttablereservationapi.restaurantmanagementsystem.mapper;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Product;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

// The nested category row is produced by CategoryMapper.
@Mapper(componentModel = "spring", uses = CategoryMapper.class)
public interface ProductMapper {

    ProductDTO convertFromProductToProductDto(Product product);

    List<ProductDTO> convertFromProductListToProductDtoList(List<Product> products);

    // The id is database generated and "category" is resolved by the service from
    // requestDTO.categoryId, so neither is mapped here.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    Product convertFromProductRequestDtoToProduct(ProductRequestDTO requestDTO);

    // Partial update: "id" identifies the row the service already loaded, absent
    // fields keep their current values, and the category is re-resolved by the
    // service only when categoryId is present in the payload.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    void updateProductFromProductUpdateDto(ProductUpdateDTO updateDTO,
                                           @MappingTarget Product product);
}
