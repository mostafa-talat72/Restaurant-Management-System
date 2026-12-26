package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductStatusDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.ProductStatusMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.ProductStatus;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.ProductStatusRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.ProductStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Read-only: every missing id or code becomes a 404 via the find*OrThrow helpers.
@Service
@RequiredArgsConstructor
public class ProductStatusServiceImpl implements ProductStatusService {

    private final ProductStatusRepo productStatusRepo;
    private final ProductStatusMapper productStatusMapper;
    private final MessageResolver messageResolver;

    @Cacheable(value = "productStatuses", key = "'all-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public List<ProductStatusDTO> getAllProductStatuses() {
        return productStatusMapper.convertFromProductStatusListToProductStatusDtoList(
                productStatusRepo.findAllByOrderByIdAsc()
        );
    }

    @Cacheable(value = "productStatuses", key = "'dto-' + #id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public ProductStatusDTO getProductStatusById(Long id) {
        return productStatusMapper.convertFromProductStatusToProductStatusDto(
                findProductStatusOrThrow(id)
        );
    }

    @Transactional(readOnly = true)
    @Override
    public ProductStatus getProductStatusEntityById(Long id) {
        return findProductStatusOrThrow(id);
    }

    @Transactional(readOnly = true)
    @Override
    public ProductStatus getProductStatusEntityByCode(String code) {
        return productStatusRepo.findByCode(code).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve("productStatus.not.found", code)
                )
        );
    }

    private ProductStatus findProductStatusOrThrow(Long id) {
        return productStatusRepo.findById(id).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve("productStatus.not.found", id)
                )
        );
    }
}
