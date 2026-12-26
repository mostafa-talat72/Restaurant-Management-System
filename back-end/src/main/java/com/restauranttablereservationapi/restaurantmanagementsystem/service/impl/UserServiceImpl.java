package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.RoleDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserUpdateDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.BadRequestException;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RoleEnum;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.UserMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Role;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.User;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.UserRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.RoleService;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

// Rules to implement: username is unique (400 on duplicate), password is stored
// hashed, roleIds are resolved through RoleService (never RoleRepo), and every
// missing id becomes a 404 via a findUserOrThrow helper.
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private final RoleService roleService;
    private final UserMapper userMapper;
    private final MessageResolver messageResolver;
    private final PasswordEncoder passwordEncoder;

    @Cacheable(value = "users", key = "'all-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Override
    public List<UserDTO> getAllUsers() {
        List<User> users = userRepo.findAll();

        return userMapper.convertFromUserListToUserDtoList(users);
    }

    @Cacheable(value = "users", key = "'dto-' + #id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Override
    public UserDTO getUserById(Long id) {
       return userMapper.convertFromUserToUserDto(findUserOrThrow(id));
    }

    @Override
    public User getUserEntityById(Long id) {
        return findUserOrThrow(id);
    }

    // Read-only transaction so the lazy role -> orderStatuses mapping in
    // RoleMapper can initialize while the EntityManager is still open. This method
    // is also called from AuthFilter (before OpenEntityManagerInView), where a
    // plain mapper call would otherwise throw LazyInitializationException and make
    // every authenticated request a 401.
    @Cacheable(value = "users", key = "'username-' + #username + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public UserDTO getUserByUsername(String username) {
        return userMapper.convertFromUserToUserDto(getUserEntityByUsername(username));
    }

    @Override
    public User getUserEntityByUsername(String username) {
        return userRepo.findByUsername(username).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve( "user.not.found", username)
                )
        );
    }

    @CacheEvict(value = "users", allEntries = true)
    @Override
    public UserDTO saveUser(UserRequestDTO requestDTO) {
        if(userRepo.existsByUsername(requestDTO.getUsername())){
            throw new BadRequestException(
                    "username",
                    messageResolver.resolve("user.username.duplicate", requestDTO.getUsername())
            );
        }

        Role role = roleService.getRoleByCode(RoleEnum.CUSTOMER);

        User user = userMapper.convertFromUserRequestDtoToUser(requestDTO);

        user.setPassword(passwordEncoder.encode(requestDTO.getPassword()));
        user.setRoles(List.of(role));

        return userMapper.convertFromUserToUserDto(
                userRepo.save(user)
        );
    }

    @Caching(evict = {
            @CacheEvict(value = "users", allEntries = true),
            @CacheEvict(value = "users", key = "'username-*'")
    })
    @Override
    public UserDTO updateUser(UserUpdateDTO updateDTO) {
        User user = findUserOrThrow(updateDTO.getId());
        if(userRepo.existsByUsernameAndIdNot(updateDTO.getUsername(), updateDTO.getId())){
            throw new BadRequestException(
                    "username",
                    messageResolver.resolve("user.username.duplicate", updateDTO.getUsername())
            );
        }


        userMapper.updateUserFromUserUpdateDto(updateDTO, user);

        if(Objects.nonNull(updateDTO.getPassword())){
            user.setPassword(passwordEncoder.encode(updateDTO.getPassword()));
        }

        return userMapper.convertFromUserToUserDto(
                userRepo.save(user)
        );
    }

    @CacheEvict(value = "users", allEntries = true)
    @Override
    public void deleteUser(Long id) {
        User user = findUserOrThrow(id);

        userRepo.delete(user);
    }

    private User findUserOrThrow(Long id){
        return userRepo.findById(id).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve("user.not.found", id)
                )
        );
    }
}
