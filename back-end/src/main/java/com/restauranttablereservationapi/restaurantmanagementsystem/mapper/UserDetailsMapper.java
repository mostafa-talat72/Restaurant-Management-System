package com.restauranttablereservationapi.restaurantmanagementsystem.mapper;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDetailsDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDetailsFormDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDetailsRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDetailsUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.UserDetails;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

// No mapping for "user": the DTO exposes only the owner id, which is exactly what
// keeps User -> UserDetails -> User from recursing.
@Mapper(componentModel = "spring", uses = LocalizedTextMapper.class)
public interface UserDetailsMapper {

    // The FK lives on this row now, so the owner is flattened to userId.
    @Mapping(source = "user.id", target = "userId")
    @Mapping(target = "name", qualifiedByName = "localized")
    @Mapping(target = "address", qualifiedByName = "localized")
    UserDetailsDTO convertFromUserDetailsToUserDetailsDto(UserDetails userDetails);

    List<UserDetailsDTO> convertFromUserDetailsListToUserDetailsDtoList(List<UserDetails> userDetails);

    @Mapping(source = "user.id", target = "userId")
    UserDetailsFormDTO convertFromUserDetailsToUserDetailsFormDto(UserDetails userDetails);

    List<UserDetailsFormDTO> convertFromUserDetailsListToUserDetailsFormDtoList(List<UserDetails> userDetails);

    // "id" is database generated; the owner comes from requestDTO.getUserId() and
    // is set by the service after resolving it, never straight from the payload.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    UserDetails convertFromUserDetailsRequestDtoToUserDetails(UserDetailsRequestDTO requestDTO);

    // Partial update: a null field keeps the value currently stored on the entity.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateUserDetailsFromUserDetailsUpdateDto(UserDetailsUpdateDTO updateDTO,
                                                  @MappingTarget UserDetails userDetails);
}
