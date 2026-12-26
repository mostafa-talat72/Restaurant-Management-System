package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDetailsDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDetailsRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDetailsUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.BadRequestException;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.UserDetailsMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.User;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.UserDetails;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.UserDetailsRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.UserDetailsService;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

// Note: this implements our own service.UserDetailsService, not Spring Security's
// interface of the same name; keep the imports explicit.
// Rules to implement: phoneNumber is unique when present (400 on duplicate) and
// every missing id becomes a 404 via a findUserDetailsOrThrow helper.
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserDetailsRepo userDetailsRepo;
    private final UserDetailsMapper userDetailsMapper;
    private final UserService userService;
    private final MessageResolver messageResolver;


    @Cacheable(value = "userDetails", key = "'dto-' + #id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Override
    public UserDetailsDTO getUserDetailsById(Long id) {
        return userDetailsMapper.convertFromUserDetailsToUserDetailsDto(
          findUserDetailsOrThrow(id)
        );
    }

    @CacheEvict(value = "userDetails", allEntries = true)
    @Override
    public UserDetailsDTO saveUserDetails(UserDetailsRequestDTO requestDTO) {
        if(Objects.nonNull(requestDTO.getPhoneNumber())
                && userDetailsRepo.existsByPhoneNumber(requestDTO.getPhoneNumber())){
            throw new BadRequestException(
                    messageResolver.resolve("userDetails.phoneNumber.duplicate", requestDTO.getPhoneNumber())
            );
        }

        User user = userService.getUserEntityById(requestDTO.getUserId());

       UserDetails userDetails = userDetailsMapper.convertFromUserDetailsRequestDtoToUserDetails(requestDTO);

       userDetails.setUser(user);

       return userDetailsMapper.convertFromUserDetailsToUserDetailsDto(
         userDetailsRepo.save(userDetails)
       );
    }

    @CacheEvict(value = "userDetails", allEntries = true)
    @Override
    public UserDetailsDTO updateUserDetails(UserDetailsUpdateDTO updateDTO) {
        UserDetails userDetails = findUserDetailsOrThrow(updateDTO.getId());

        if(Objects.nonNull(updateDTO.getPhoneNumber())
                && userDetailsRepo.existsByPhoneNumberAndIdNot(updateDTO.getPhoneNumber(), updateDTO.getId())){
            throw new BadRequestException(
                    messageResolver.resolve("userDetails.phoneNumber.duplicate", updateDTO.getPhoneNumber())
            );
        }


        userDetailsMapper.updateUserDetailsFromUserDetailsUpdateDto(updateDTO, userDetails);

        return userDetailsMapper.convertFromUserDetailsToUserDetailsDto(
                userDetailsRepo.save(userDetails)
        );
    }

    @CacheEvict(value = "userDetails", allEntries = true)
    @Override
    public void deleteUserDetails(Long id) {
       UserDetails userDetails = findUserDetailsOrThrow(id);

       userDetailsRepo.delete(userDetails);
    }

    private UserDetails findUserDetailsOrThrow(Long id){
        return userDetailsRepo.findById(id).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve("userDetails.not.found", id)
                )
        );
    }
}
