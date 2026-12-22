package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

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

    @Transactional(readOnly = true)
    @Override
    public Page<ProductDTO> getAllProducts(Integer page, Integer size) {
        Pageable pageable = repoHelper.checkPageValidation(page,size);
        Page<Product> products = productRepo.findAll(pageable);

        return products.map(
                productMapper::convertFromProductToProductDto
        );
    }

    @Transactional(readOnly = true)
    @Override
    public Page<ProductDTO> getProductsByCategoryId(Long categoryId, Integer page, Integer size) {
        // An unknown category returns an empty list, not a 404: this is a filter,
        // and CategoryService owns the "does this category exist" rule.
        Pageable pageable = repoHelper.checkPageValidation(page,size);

        Page<Product> products = productRepo.findByCategoryIdOrderByIdAsc(categoryId, pageable);

        return products.map(
                productMapper::convertFromProductToProductDto
        );
    }

    @Transactional(readOnly = true)
    @Override
    public ProductDTO getProductById(Long id) {
        return productMapper.convertFromProductToProductDto(
                findProductOrThrow(id)
        );
    }

    @Transactional(readOnly = true)
    @Override
    public ProductFormDTO getProductFormById(Long id) {
        return productMapper.convertFromProductToProductFormDto(
                findProductOrThrow(id)
        );
    }

    @Transactional(readOnly = true)
    @Override
    public Product getProductEntityById(Long id) {
        return findProductOrThrow(id);
    }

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
        // The request carries a flat categoryId; the relation is resolved here so an
        // unknown one fails with 404 instead of ORA-02291 surfacing as a 500.
        product.setCategory(restaurantHelper.getCategoryEntityById(requestDTO.getCategoryId()));

        return productMapper.convertFromProductToProductFormDto(
                productRepo.save(product)
        );
    }

    @Transactional
    @Override
    public List<ProductFormDTO> saveProducts(List<ProductRequestDTO> requestDTOs) {
        // One save per row so every element goes through the same name check.
        return requestDTOs.stream().map(this::saveProduct).toList();
    }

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
        // A missing categoryId means "keep the current category", so the relation is
        // only re-resolved when the payload actually carries one.
        if (Objects.nonNull(updateDTO.getCategoryId())) {
            product.setCategory(restaurantHelper.getCategoryEntityById(updateDTO.getCategoryId()));
        }
        productMapper.updateProductFromProductUpdateDto(updateDTO, product);

        return productMapper.convertFromProductToProductFormDto(
                productRepo.save(product)
        );
    }

    @Transactional
    @Override
    public List<ProductFormDTO> updateProducts(List<ProductUpdateDTO> updateDTOs) {
        return updateDTOs.stream().map(this::updateProduct).toList();
    }

    @Transactional
    @Override
    public void deleteProduct(Long id) {
        Product product = findProductOrThrow(id);

        productRepo.delete(product);
    }

    @Transactional
    @Override
    public void deleteProducts(List<Long> ids) {
        // Sorted for a stable delete order, distinct so the same id is not deleted twice.
        ids.stream().distinct().sorted().forEach(this::deleteProduct);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<ProductDTO> search(String key, Integer page, Integer size) {
        key = Objects.nonNull(key)? key.trim(): "";

        if(key.isBlank()){
            return getAllProducts(page, size);
        }
        Pageable pageable = repoHelper.checkPageValidation(page, size);
        Page<Product> products = productRepo.search(key, pageable);
        return products.map(
                productMapper::convertFromProductToProductDto
        );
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
