package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.PageDto;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductFormDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.BadRequestException;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RepoHelper;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RestaurantHelper;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.ProductMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Product;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.ProductRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;

// Rules: unique name, category resolved through RestaurantHelper (unknown id ->
// 404), and a missing categoryId on update means "keep the current category".
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepo productRepo;
    private final ProductMapper productMapper;
    private final MessageResolver messageResolver;
    private final RepoHelper repoHelper;
    private final RestaurantHelper restaurantHelper;

    @Cacheable(value = "products", key = "#page + '-' + #size + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public PageDto<ProductDTO> getAllProducts(Integer page, Integer size) {
        Pageable pageable = repoHelper.checkPageValidation(page,size);
        Page<Product> products = productRepo.findAll(pageable);

        // Convert to the plain PageDto before returning so the cached value
        // deserializes cleanly (PageImpl has no creator for Jackson).
        return PageDto.from(products.map(
                productMapper::convertFromProductToProductDto
        ));
    }

    @Cacheable(value = "products", key = "#categoryId + '-' + #page + '-' + #size + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public PageDto<ProductDTO> getProductsByCategoryId(Long categoryId, Integer page, Integer size) {
        // An unknown category returns an empty list, not a 404: this is a filter,
        // and CategoryService owns the "does this category exist" rule.
        Pageable pageable = repoHelper.checkPageValidation(page,size);

        Page<Product> products = productRepo.findByCategoryIdOrderByIdAsc(categoryId, pageable);

        return PageDto.from(products.map(
                productMapper::convertFromProductToProductDto
        ));
    }

    @Cacheable(value = "products", key = "'dto-' + #id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public ProductDTO getProductById(Long id) {
        return productMapper.convertFromProductToProductDto(
                findProductOrThrow(id)
        );
    }

    @Cacheable(value = "products", key = "'form-' + #id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public ProductFormDTO getProductFormById(Long id) {
        return productMapper.convertFromProductToProductFormDto(
                findProductOrThrow(id)
        );
    }

    @Cacheable(value = "products", key = "'entity-' + #id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public Product getProductEntityById(Long id) {
        return findProductOrThrow(id);
    }

    @CacheEvict(value = "products", allEntries = true)
    @Cacheable(value = "products", key = "'form-' + #result.id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional
    @Override
    public ProductFormDTO saveProduct(ProductRequestDTO requestDTO) {
        if (productRepo.existsByName(requestDTO.getName())) {
            throw new BadRequestException(
                    messageResolver.resolve("product.name.duplicate"
                            , localizedLabel(requestDTO.getName()))
            );
        }
        Product product = productMapper.convertFromProductRequestDtoToProduct(requestDTO);
        // The request carries flat ids; both relations are resolved here so an
        // unknown one fails with 404 instead of ORA-02291 surfacing as a 500.
        product.setCategory(restaurantHelper.getCategoryEntityById(requestDTO.getCategoryId()));
        product.setStatus(restaurantHelper.getProductStatusEntityById(requestDTO.getStatusId()));

        return productMapper.convertFromProductToProductFormDto(
                productRepo.save(product)
        );
    }

    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    @Override
    public List<ProductFormDTO> saveProducts(List<ProductRequestDTO> requestDTOs) {
        // One save per row so every element goes through the same name check.
        return requestDTOs.stream().map(this::saveProduct).toList();
    }

    @CacheEvict(value = "products", allEntries = true)
    @CachePut(value = "products", key = "'form-' + #result.id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()")
    @Transactional
    @Override
    public ProductFormDTO updateProduct(ProductUpdateDTO updateDTO) {
        Product product = findProductOrThrow(updateDTO.getId());

        // Only when the name is actually changing; a null name means "keep it".
        if (Objects.nonNull(updateDTO.getName())
                && productRepo.existsByNameAndIdNot(updateDTO.getName(), updateDTO.getId())) {
            throw new BadRequestException(
                    messageResolver.resolve("product.name.duplicate"
                            , localizedLabel(updateDTO.getName()))
            );
        }
        // A missing categoryId/statusId means "keep the current value", so the
        // relations are only re-resolved when the payload actually carries them.
        if (Objects.nonNull(updateDTO.getCategoryId())) {
            product.setCategory(restaurantHelper.getCategoryEntityById(updateDTO.getCategoryId()));
        }
        if (Objects.nonNull(updateDTO.getStatusId())) {
            product.setStatus(restaurantHelper.getProductStatusEntityById(updateDTO.getStatusId()));
        }
        productMapper.updateProductFromProductUpdateDto(updateDTO, product);

        return productMapper.convertFromProductToProductFormDto(
                productRepo.save(product)
        );
    }

    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    @Override
    public List<ProductFormDTO> updateProducts(List<ProductUpdateDTO> updateDTOs) {
        return updateDTOs.stream().map(this::updateProduct).toList();
    }

    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    @Override
    public void deleteProduct(Long id) {
        Product product = findProductOrThrow(id);

        productRepo.delete(product);
    }

    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    @Override
    public void deleteProducts(List<Long> ids) {
        // Sorted for a stable delete order, distinct so the same id is not deleted twice.
        ids.stream().distinct().sorted().forEach(this::deleteProduct);
    }

    @Cacheable(value = "products", key = "'search-' + #key + '-page-' + #page + '-size-' + #size + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()")
    @Transactional(readOnly = true)
    @Override
    public PageDto<ProductDTO> search(String key, Integer page, Integer size) {
        key = Objects.nonNull(key)? key.trim(): "";

        if(key.isBlank()){
            return getAllProducts(page, size);
        }
        Pageable pageable = repoHelper.checkPageValidation(page, size);
        Page<Product> products = productRepo.search(key, pageable);
        return PageDto.from(products.map(
                productMapper::convertFromProductToProductDto
        ));
    }


    // Error messages name one value, not the whole JSON map.
    private String localizedLabel(Map<String, String> value) {
        if (value == null) {
            return "";
        }
        return value.getOrDefault("en",
                value.getOrDefault("ar", value.toString()));
    }


    // The only place where a missing id becomes a 404.
    private Product findProductOrThrow(Long id) {
        return productRepo.findById(id).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve("product.not.found"
                                , id)
                )
        );
    }
}
