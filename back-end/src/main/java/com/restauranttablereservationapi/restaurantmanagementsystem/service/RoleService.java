package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.RoleDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RoleEnum;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Role;

import java.util.List;

// Read-only role contract; "code" is the unique lookup value and user save/update
// resolves its roleIds through getRolesByIds.
public interface RoleService {

    List<RoleDTO> getAllRoles();

    RoleDTO getRoleById(Long id);

    // Lookup by the unique "code" value; a missing code is a 404, same as a missing id.
    Role getRoleByCode(RoleEnum code);

}
