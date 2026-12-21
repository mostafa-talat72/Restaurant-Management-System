package com.restauranttablereservationapi.restaurantmanagementsystem.mapper;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserFormDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.User;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

// The nested profile and the role list are produced by their own mappers.
@Mapper(componentModel = "spring", uses = {RoleMapper.class, UserDetailsMapper.class})
public interface UserMapper {

    UserDTO convertFromUserToUserDto(User user);

    List<UserDTO> convertFromUserListToUserDtoList(List<User> users);

    UserFormDTO convertFromUserToUserFormDto(User user);

    List<UserFormDTO> convertFromUserListToUserFormDtoList(List<User> users);

    // "id" comes from the sequence, roles are resolved by UserService through
    // RoleService, and the profile row is managed on its own resource, so none of
    // them can be filled from this payload.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userDetails", ignore = true)
    @Mapping(target = "roles", ignore = true)
    User convertFromUserRequestDtoToUser(UserRequestDTO requestDTO);

    // Partial update: "id" identifies the row the service already loaded, and a
    // null field must keep the value currently stored on the entity.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userDetails", ignore = true)
    @Mapping(target = "roles", ignore = true)
    void updateUserFromUserUpdateDto(UserUpdateDTO updateDTO, @MappingTarget User user);
}
