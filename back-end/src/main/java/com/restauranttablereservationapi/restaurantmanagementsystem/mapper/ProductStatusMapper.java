package com.restauranttablereservationapi.restaurantmanagementsystem.mapper;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductStatusDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductStatusFormDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductStatusRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductStatusUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.ProductStatus;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", uses = LocalizedTextMapper.class)
public interface ProductStatusMapper {

    @Mapping(target = "name", qualifiedByName = "localized")
    ProductStatusDTO convertFromProductStatusToProductStatusDto(ProductStatus productStatus);

    List<ProductStatusDTO> convertFromProductStatusListToProductStatusDtoList(List<ProductStatus> productStatuses);

    ProductStatusFormDTO convertFromProductStatusToProductStatusFormDto(ProductStatus productStatus);

    List<ProductStatusFormDTO> convertFromProductStatusListToProductStatusFormDtoList(List<ProductStatus> productStatuses);

    // The id is database generated, never sent by the client.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "products", ignore = true)
    ProductStatus convertFromProductStatusRequestDtoToProductStatus(ProductStatusRequestDTO requestDTO);

    // Partial update: a null field keeps the value currently stored on the entity.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "products", ignore = true)
    void updateProductStatusFromProductStatusUpdateDto(ProductStatusUpdateDTO updateDTO,
                                                       @MappingTarget ProductStatus productStatus);
}
