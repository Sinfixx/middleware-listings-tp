package com.app.listings.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.Customizer;

/**
 * Configures Keycloak JWT validation. Listing reads remain public and
 * writes require a valid authenticated token; role mapping is added in Step 4.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/register", "/actuator/**", "/v3/api-docs/**",
                                "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.GET, "/listings", "/listings/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/listings", "/listings/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/listings/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/listings/**").authenticated()
                        .anyRequest().authenticated());
        return http.build();
    }
}
