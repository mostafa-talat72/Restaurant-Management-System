package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ChefDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ChefRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ChefUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.BadRequestException;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.ChefMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Chef;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.ChefRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.ChefService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

// Rules: the three social links are unique (checked through ChefRepo before
// insert/update), and every missing id goes through findChefOrThrow (404).
@Service
@RequiredArgsConstructor
public class ChefServiceImpl implements ChefService {

    private final ChefRepo chefRepo;
    private final ChefMapper chefMapper;
    private final MessageResolver messageResolver;

    @Cacheable(value = "chefs", key = "'all-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public List<ChefDTO> getAllChefs() {
        // Chefs are listed in insertion order (ID ASC), the same contract as products.
        List<Chef> chefs = chefRepo.findAll();

        return chefMapper.convertFromChefListToChefDtoList(chefs);
    }

    @Cacheable(value = "chefs", key = "'dto-' + #id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public ChefDTO getChefById(Long id) {
        return chefMapper.convertFromChefToChefDto(findChefOrThrow(id));
    }

    @CacheEvict(value = "chefs", allEntries = true)
    @Transactional
    @Override
    public ChefDTO saveChef(ChefRequestDTO requestDTO) {

        // All three links are optional, so a null value is skipped instead of queried.
        if(Objects.nonNull(requestDTO.getFacebookLink())
                && chefRepo.existsByFacebookLink(requestDTO.getFacebookLink())){
            throw new BadRequestException(
                    messageResolver.resolve("chef.facebook.duplicate", requestDTO.getFacebookLink())
            );
        }

        if(Objects.nonNull(requestDTO.getInstagramLink())
                && chefRepo.existsByInstagramLink(requestDTO.getInstagramLink())){
            throw new BadRequestException(
                    messageResolver.resolve("chef.instagram.duplicate", requestDTO.getInstagramLink())
            );
        }

        if(Objects.nonNull(requestDTO.getTwitterLink())
                && chefRepo.existsByInstagramLink(requestDTO.getTwitterLink())){
            throw new BadRequestException(
                    messageResolver.resolve("chef.twitter.duplicate", requestDTO.getTwitterLink())
            );
        }

        Chef chef = chefMapper.convertFromChefRequestDtoToChef(requestDTO);

        return chefMapper.convertFromChefToChefDto(
                chefRepo.save(chef)
        );
    }

    @CacheEvict(value = "chefs", allEntries = true)
    @Transactional
    @Override
    public ChefDTO updateChef(ChefUpdateDTO updateDTO) {

        // Load first: the row must exist before any duplicate check is meaningful.
        Chef chef = findChefOrThrow(updateDTO.getId());

        if(Objects.nonNull(updateDTO.getFacebookLink())
                && chefRepo.existsByFacebookLinkAndIdNot(updateDTO.getFacebookLink(), updateDTO.getId())){
            throw new BadRequestException(
                    messageResolver.resolve("chef.facebook.duplicate", updateDTO.getFacebookLink())
            );
        }

        if(Objects.nonNull(updateDTO.getInstagramLink())
                && chefRepo.existsByInstagramLinkAndIdNot(updateDTO.getInstagramLink(), updateDTO.getId())){
            throw new BadRequestException(
                    messageResolver.resolve("chef.instagram.duplicate", updateDTO.getInstagramLink())
            );
        }

        if(Objects.nonNull(updateDTO.getTwitterLink())
                && chefRepo.existsByInstagramLinkAndIdNot(updateDTO.getTwitterLink(),updateDTO.getId())){
            throw new BadRequestException(
                    messageResolver.resolve("chef.twitter.duplicate", updateDTO.getTwitterLink())
            );
        }

        chefMapper.updateChefFromChefUpdateDto(updateDTO, chef);

        return chefMapper.convertFromChefToChefDto(
                chefRepo.save(chef)
        );
    }

    @CacheEvict(value = "chefs", allEntries = true)
    @Transactional
    @Override
    public void deleteChef(Long id) {
        Chef chef = findChefOrThrow(id);

        chefRepo.delete(chef);
    }

    // The only place where a missing id becomes a 404.
    private Chef findChefOrThrow(Long id){
        return chefRepo.findById(id).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve("chef.not.found", id)
                )
        );
    }
}
