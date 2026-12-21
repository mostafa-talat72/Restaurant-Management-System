package com.restauranttablereservationapi.restaurantmanagementsystem.mapper;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.RoleDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.RoleFormDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.RoleRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.RoleUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Role;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", uses = {OrderStatusMapper.class, LocalizedTextMapper.class})
public interface RoleMapper {

    @Mapping(target = "name", qualifiedByName = "localized")
    RoleDTO convertFromRoleToRoleDto(Role role);

    List<RoleDTO> convertFromRoleListToRoleDtoList(List<Role> roles);

    RoleFormDTO convertFromRoleToRoleFormDto(Role role);

    List<RoleFormDTO> convertFromRoleListToRoleFormDtoList(List<Role> roles);

    // Turns the roles resolved by RoleService.getRolesByIds back into entities the
    // User can hold; "users" and the status mapping are managed by their own
    // resources, so they stay untouched here.
    @Mapping(target = "users", ignore = true)
    @Mapping(target = "orderStatuses", ignore = true)
    @Mapping(target = "name", qualifiedByName = "localizedMap")
    Role convertFromRoleDtoToRole(RoleDTO roleDTO);

    List<Role> convertFromRoleDtoListToRoleList(List<RoleDTO> roleDTOs);

    // "id" is database generated, "users" is the inverse side of the relation,
    // and statuses are assigned through the role-status mapping.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "users", ignore = true)
    @Mapping(target = "orderStatuses", ignore = true)
    Role convertFromRoleRequestDtoToRole(RoleRequestDTO requestDTO);

    // Partial update: a null code keeps the value currently stored on the entity.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "users", ignore = true)
    @Mapping(target = "orderStatuses", ignore = true)
    void updateRoleFromRoleUpdateDto(RoleUpdateDTO updateDTO, @MappingTarget Role role);
}
