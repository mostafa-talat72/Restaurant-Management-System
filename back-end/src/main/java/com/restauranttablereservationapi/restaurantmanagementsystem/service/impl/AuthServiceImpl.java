package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.config.security.token.TokenHandler;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.AuthResponseDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.RoleDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.UnauthorizedException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RoleEnum;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.AuthService;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final MessageResolver messageResolver;
    private final TokenHandler tokenHandler;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthResponseDTO login(UserRequestDTO userRequestDTO) {
        UserDTO userDTO;

        try {
            userDTO = userService.getUserByUsername(userRequestDTO.getUsername());
        } catch (NotFoundException ex) {
            // Same answer as a wrong password, so the endpoint cannot be used to
            // probe which usernames exist.
            throw invalidCredentials();
        }

        String rawPassword = userRequestDTO.getPassword();

        // A missing password must fail here too: bean validation only runs on the
        // HTTP layer, so a direct call would otherwise issue a token.
        if (Objects.isNull(rawPassword)
                || !passwordEncoder.matches(rawPassword, userDTO.getPassword())) {
            throw invalidCredentials();
        }


        return new AuthResponseDTO(userRequestDTO.getUsername()
                ,tokenHandler.createToken(userDTO)
                , userDTO.getRoles().stream().map(RoleDTO::getCode).toList());
    }

    @Override
    public AuthResponseDTO signUp(UserRequestDTO userRequestDTO) {
        UserDTO userDTO = userService.saveUser(userRequestDTO);
        return new AuthResponseDTO(userRequestDTO.getUsername()
                ,tokenHandler.createToken(userDTO)
                , userDTO.getRoles().stream().map(RoleDTO::getCode).toList());    }

    @Override
    public AuthResponseDTO loginStaff(UserRequestDTO userRequestDTO) {
        UserDTO userDTO;
        try {
            userDTO = userService.getUserByUsername(userRequestDTO.getUsername());
            if(!isStaff(userDTO.getRoles())){
                throw  invalidCredentials();
            }
        }catch (NotFoundException ex){
            throw invalidCredentials();
        }
        String rawPassword = userRequestDTO.getPassword();
        if(Objects.isNull(rawPassword) ||
                !passwordEncoder.matches(rawPassword, userDTO.getPassword())){
            throw invalidCredentials();
        }

        return new AuthResponseDTO(
                userRequestDTO.getUsername(),
                tokenHandler.createToken(userDTO),
                userDTO.getRoles().stream().map(RoleDTO::getCode).toList()
        );
    }

    private UnauthorizedException invalidCredentials() {
        return new UnauthorizedException(
                messageResolver.resolve("auth.invalid.credentials")
        );
    }

    private boolean isStaff(List<RoleDTO> roleDTOList){
        Set<String> roles = EnumSet.complementOf(
                EnumSet.of(RoleEnum.CUSTOMER)
        ).stream().map(Enum::name).collect(Collectors.toSet());
       return roleDTOList.stream()
                .anyMatch(roleDTO -> roles.contains(roleDTO.getCode()));
    }
}
