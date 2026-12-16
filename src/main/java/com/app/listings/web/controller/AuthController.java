package com.app.listings.web.controller;

import com.app.listings.application.service.UserService;
import com.app.listings.domain.entity.User;
import com.app.listings.web.dto.UserResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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
}
