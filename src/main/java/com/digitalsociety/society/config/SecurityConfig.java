package com.digitalsociety.society.config;

import com.digitalsociety.society.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/societies").hasRole("SUPER_ADMIN")
                        .requestMatchers(HttpMethod.POST,   "/api/v1/flats").hasAnyRole("SUPER_ADMIN", "SOCIETY_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/flats/**").hasAnyRole("SUPER_ADMIN", "SOCIETY_ADMIN")
                        .requestMatchers(HttpMethod.POST,   "/api/v1/parking").hasAnyRole("SUPER_ADMIN", "SOCIETY_ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/v1/parking/**").hasAnyRole("SUPER_ADMIN", "SOCIETY_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/parking/**").hasAnyRole("SUPER_ADMIN", "SOCIETY_ADMIN")
                        .requestMatchers(HttpMethod.GET,    "/api/v1/parking").hasRole("SUPER_ADMIN")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}