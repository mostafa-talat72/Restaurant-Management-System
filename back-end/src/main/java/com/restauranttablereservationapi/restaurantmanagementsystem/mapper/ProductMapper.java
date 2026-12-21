package com.restauranttablereservationapi.restaurantmanagementsystem.mapper;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductFormDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Product;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

// The nested category/status rows are produced by their own mappers.
@Mapper(componentModel = "spring", uses = {CategoryMapper.class, ProductStatusMapper.class, LocalizedTextMapper.class})
public interface ProductMapper {

    // Response fields are plain Strings: pick the translation matching the
    // request language (Accept-Language) instead of returning the whole Map.
    @Mapping(target = "name", qualifiedByName = "localized")
    @Mapping(target = "description", qualifiedByName = "localized")
    ProductDTO convertFromProductToProductDto(Product product);

    List<ProductDTO> convertFromProductListToProductDtoList(List<Product> products);

    // Form view: localized fields stay Map so the edit form gets every language.
    ProductFormDTO convertFromProductToProductFormDto(Product product);

    List<ProductFormDTO> convertFromProductListToProductFormDtoList(List<Product> products);

    // The id is database generated and "category"/"status" are resolved by the
    // service from requestDTO.categoryId/statusId, so none of them is mapped here.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "status", ignore = true)
    Product convertFromProductRequestDtoToProduct(ProductRequestDTO requestDTO);

    // Partial update: "id" identifies the row the service already loaded, absent
    // fields keep their current values, and the category/status are re-resolved
    // by the service only when their ids are present in the payload.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "status", ignore = true)
    void updateProductFromProductUpdateDto(ProductUpdateDTO updateDTO,
                                           @MappingTarget Product product);
}
