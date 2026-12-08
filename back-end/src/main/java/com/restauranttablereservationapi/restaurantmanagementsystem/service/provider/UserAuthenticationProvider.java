package com.restauranttablereservationapi.restaurantmanagementsystem.service.provider;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.RoleDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.CustomUserDetails;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.UserService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserAuthenticationProvider implements AuthenticationProvider {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final MessageResolver messageResolver;

    @Override
    public @Nullable Authentication authenticate(@NonNull Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String password = authentication.getCredentials().toString();

        UserDTO userDTO = userService.getUserByUsername(username);

        if(Objects.isNull(userDTO)){
            throw new UsernameNotFoundException(messageResolver.resolve("user.auth.not.found", username));
        }

        if(!passwordEncoder.matches(password, userDTO.getPassword())){
            throw new BadCredentialsException(messageResolver.resolve("auth.invalid.credentials"));
        }

        List<RoleDTO> roleDTOS = userDTO.getRoles();
        if(roleDTOS.isEmpty()){
            throw new InsufficientAuthenticationException(messageResolver.resolve("user.auth.roles.empty"));
        }
        return new UsernamePasswordAuthenticationToken(
                new CustomUserDetails(userDTO),
                userDTO.getPassword(),
                getAuthorities(roleDTOS)
        );
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }


    private Set<SimpleGrantedAuthority>  getAuthorities(List<RoleDTO> roles){
        return roles.stream()
                .map(roleDTO -> new SimpleGrantedAuthority("ROLE_" + roleDTO.getCode()))
                .collect(Collectors.toSet());
    }
}


