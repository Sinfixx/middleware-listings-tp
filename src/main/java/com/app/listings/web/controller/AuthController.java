package com.app.listings.web.controller;

import com.app.listings.application.service.UserService;
import com.app.listings.domain.entity.User;
import com.app.listings.web.dto.UserResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Authentication endpoints. Local registration is disabled in TP2 because
 * Keycloak is the identity provider.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ProblemDetail register() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "feature deprecated in TP2 — see Step 5");
    }

    @GetMapping("/me")
    public UserResponseDto me(Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        return UserResponseDto.from(user);
    }

    @GetMapping("/whoami")
    public Map<String, Object> whoami(@AuthenticationPrincipal Jwt jwt) {
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("sub", jwt.getSubject());
        claims.put("preferred_username", jwt.getClaimAsString("preferred_username"));
        claims.put("roles", realmRoles(jwt));
        return claims;
    }

    private List<String> realmRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
            return List.of();
        }

        List<String> roleNames = new ArrayList<>();
        for (Object role : roles) {
            if (role instanceof String roleName) {
                roleNames.add(roleName);
            }
        }
        return roleNames;
    }
}
