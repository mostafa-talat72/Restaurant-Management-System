package com.restauranttablereservationapi.restaurantmanagementsystem.config.security;

import com.restauranttablereservationapi.restaurantmanagementsystem.config.security.token.TokenHandler;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.CustomUserDetails;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Objects;

// Populates the security context from a Bearer token when one is present. It never
// rejects a request by itself: which routes need authentication is decided in
// SecurityConfig, so public endpoints keep working without a token.
// Not a @Component on purpose: SecurityConfig adds it to the chain explicitly, and
// a Filter bean would also be auto-registered by Boot and run twice.
public class AuthFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final TokenHandler tokenHandler;

    public AuthFilter(TokenHandler tokenHandler) {
        this.tokenHandler = tokenHandler;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (Objects.nonNull(header) && header.startsWith(BEARER_PREFIX)) {
            String token = header.substring(BEARER_PREFIX.length()).trim();

            if (!token.isEmpty()) {
                UserDTO userDTO = tokenHandler.validateToken(token);
                if (Objects.nonNull(userDTO)) {
                    CustomUserDetails principal = new CustomUserDetails(userDTO);

                    SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(
                                    principal,
                                    null,
                                    principal.getAuthorities()
                            )
                    );
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/auth") ||
                request.getRequestURI().startsWith("/v3") ||
                request.getRequestURI().startsWith("/swagger-ui");
    }
}
