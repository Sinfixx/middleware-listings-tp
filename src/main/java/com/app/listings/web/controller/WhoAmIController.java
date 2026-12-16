package com.app.listings.web.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Exposes the authenticated identity claims supplied by Keycloak.
 */
@RestController
@RequestMapping("/auth")
public class WhoAmIController {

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
