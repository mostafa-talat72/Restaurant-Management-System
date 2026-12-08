package com.restauranttablereservationapi.restaurantmanagementsystem.config.security.token;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.RoleDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class TokenHandler {

    private final SecretKey key;
    private final JwtParser jwtParser;
    private final Duration time;
    private final UserService userService;

    public TokenHandler(@Value("${token.secret}") String secret,
                        @Value("${token.time}") Duration time,
                        UserService userService) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.jwtParser = Jwts.parser().verifyWith(key).build();
        this.time = time;
        this.userService = userService;
    }

    public String createToken(UserDTO userDTO) {

        Date issueDate = new Date();

        Date expireDate = Date.from(issueDate.toInstant().plus(time));

        // A fresh builder per call: JwtBuilder is stateful, so a shared instance
        // would mix claims between concurrent logins.
        return Jwts.builder()
                .signWith(key)
                .subject(userDTO.getUsername())
                .issuedAt(issueDate)
                .expiration(expireDate)
                .claim("roles", roleCodes(userDTO))
                .compact();
    }

    public UserDTO validateToken(String token) {

        try {
            // parseSignedClaims rejects a bad signature and an expired token.
            Claims claims = jwtParser.parseSignedClaims(token).getPayload();

            return userService.getUserByUsername(claims.getSubject());
        } catch (Exception e) {
            return null;
        }
    }

    private Set<String> roleCodes(UserDTO userDTO) {
        if (Objects.isNull(userDTO.getRoles())) {
            return Set.of();
        }

        return userDTO.getRoles().stream()
                .map(RoleDTO::getCode)
                .collect(Collectors.toSet());
    }
}
