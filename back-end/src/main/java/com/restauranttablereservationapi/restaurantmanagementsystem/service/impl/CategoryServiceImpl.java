package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.CategoryDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.CategoryRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.CategoryUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.BadRequestException;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RestaurantHelper;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.CategoryMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Category;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.CategoryRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;

// Rules: unique name on insert and update, a category that still has products
// cannot be deleted, and every missing id goes through findCategoryOrThrow (404).
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepo categoryRepo;
    private final CategoryMapper categoryMapper;
    private final RestaurantHelper restaurantHelper;

    private final MessageResolver messageResolver;

    @Cacheable(value = "categories", key = "'all-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public List<CategoryDTO> getAllCategories() {
        // Categories are browsed by name, so this list is alphabetical (unlike the
        // product lists, which are ID ASC).
        List<Category> categories = categoryRepo.findAll(Sort.by("name"));

        return categoryMapper.convertFromCategoryListToCategoryDtoList(categories);
    }

    @Cacheable(value = "categories", key = "'dto-' + #id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public CategoryDTO getCategoryById(Long id) {
        return categoryMapper.convertFromCategoryToCategoryDto(
                findCategoryOrThrow(id)
        );
    }


    @CacheEvict(value = "categories", allEntries = true)
    @Transactional
    @Override
    public CategoryDTO saveCategory(CategoryRequestDTO requestDTO) {
        // Name is unique in the DB; checking first turns ORA-00001 into a 400.
        if(categoryRepo.existsByName(requestDTO.getName())){
            throw new BadRequestException(
                    messageResolver.resolve( "category.name.duplicate"
                            ,localizedLabel(requestDTO.getName()))
            );
        }
        Category category = categoryMapper.convertFromCategoryRequestDtoToCategory(requestDTO);

        return categoryMapper.convertFromCategoryToCategoryDto(
                categoryRepo.save(category)
        );
    }

    @CacheEvict(value = "categories", allEntries = true)
    @Transactional
    @Override
    public List<CategoryDTO> saveCategories(List<CategoryRequestDTO> requestDTOs) {
       // One save per row so every element goes through the same duplicate check.
       return requestDTOs.stream().map(this::saveCategory).toList();
    }

    @CacheEvict(value = "categories", allEntries = true)
    @Transactional
    @Override
    public CategoryDTO updateCategory(CategoryUpdateDTO updateDTO) {
        Category category = findCategoryOrThrow(updateDTO.getId());

        // Compare against the incoming name: the loaded entity still holds the old
        // one, so using category.getName() here would never detect a rename clash.
        if(Objects.nonNull(updateDTO.getName())
                && categoryRepo.existsByNameAndIdNot(updateDTO.getName(), updateDTO.getId())){
            throw new BadRequestException(
                    messageResolver.resolve( "category.name.duplicate"
                            ,localizedLabel(updateDTO.getName()))
            );
        }
        categoryMapper.updateCategoryFromCategoryUpdateDto(updateDTO, category);

        return categoryMapper.convertFromCategoryToCategoryDto(
                categoryRepo.save(category)
        );
    }

    @CacheEvict(value = "categories", allEntries = true)
    @Transactional
    @Override
    public List<CategoryDTO> updateCategories(List<CategoryUpdateDTO> updateDTOs) {
        // Same per-row path as the bulk save, so each element is checked separately.
        return updateDTOs.stream().map(this::updateCategory).toList();
    }

    @CacheEvict(value = "categories", allEntries = true)
    @Transactional
    @Override
    public void deleteCategory(Long id) {
        Category category = findCategoryOrThrow(id);

        // The FK would reject the delete anyway; this check turns it into a 400.
        if(restaurantHelper.hasProductsByCategoryId(id)){
            throw new BadRequestException(
                    messageResolver.resolve( "category.has.products"
                            ,id)
            );
        }

        categoryRepo.delete(category);
    }

    @CacheEvict(value = "categories", allEntries = true)
    @Transactional
    @Override
    public void deleteCategories(List<Long> ids) {
        ids.stream().distinct().sorted().forEach(this::deleteCategory);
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
    private Category findCategoryOrThrow(Long id){
        return categoryRepo.findById(id).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve(  "category.not.found"
                                ,id)
                )
        );
    }

}
