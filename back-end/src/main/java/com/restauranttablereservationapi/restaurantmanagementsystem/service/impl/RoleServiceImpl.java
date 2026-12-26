package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.RoleDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RoleEnum;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.RoleMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Role;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.RoleRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

// Read-only: every missing id or code becomes a 404 via findRoleOrThrow /
// findByCode(...).orElseThrow.
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepo roleRepo;
    private final RoleMapper roleMapper;
    private final MessageResolver messageResolver;

    @Cacheable(value = "roles", key = "'all-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Override
    public List<RoleDTO> getAllRoles() {
        List<Role> roles = roleRepo.findAll() ;

        return roleMapper.convertFromRoleListToRoleDtoList(roles);
    }

    @Cacheable(value = "roles", key = "'dto-' + #id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Override
    public RoleDTO getRoleById(Long id) {
        return roleMapper.convertFromRoleToRoleDto(findRoleOrThrow(id));
    }

    @Override
    public Role getRoleByCode(RoleEnum codeRoleEnum) {
        String code = codeRoleEnum.name();

        return roleRepo.findByCode(code).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve("role.code.not.found", code)
                )
        );
    }

    private Role findRoleOrThrow(Long id){
        return roleRepo.findWithOrderStatusesById(id).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve("role.not.found", id)
                )
        );
    }
}
