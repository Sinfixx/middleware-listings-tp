package com.app.listings.web.controller;

import com.app.listings.application.service.UserService;
import com.app.listings.domain.entity.User;
import com.app.listings.web.dto.UserRequestDto;
import com.app.listings.web.dto.UserResponseDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * AUTH controller - non-versioned endpoints.
 * The two endpoints below are **stubs** the student wires in exercise.md Step 1:
 *  - POST /auth/register : create the account (201, 409, 422)
 *  - GET  /auth/me       : current HTTP-Basic authenticated account (200 / 401)
 *
 * Everything else (UserDetailsService, hashing, uniqueness, 409 / 422 handlers,
 * filter chain) is already provided — see UserService, GlobalExceptionHandler
 * and SecurityConfig. Note: there is NO login endpoint - authentication is
 * HTTP Basic (Step 1).
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(
        @Valid @RequestBody UserRequestDto request) {
        User user = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponseDto.from(user));
    }

    @GetMapping("/me")
    public UserResponseDto me(Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        return UserResponseDto.from(user);
    }
}
