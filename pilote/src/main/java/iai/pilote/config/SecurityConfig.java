package iai.pilote.config;

import iai.pilote.config.SecurityConfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                    .sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authorize -> authorize
                    .requestMatchers(
                            "/api/v1/auth/login",
                            "/v3/api-docs/**",
                            "/swagger-ui/**")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/v1/notifications")
                    .hasAnyRole("DIRECTION", "COLLABORATEUR")
                    .requestMatchers(HttpMethod.PUT, "/api/v1/notifications/*/lecture")
                    .hasAnyRole("DIRECTION", "COLLABORATEUR")
                    .requestMatchers(HttpMethod.POST, "/api/v1/organisations")
                    .hasAnyRole("DIRECTION", "COLLABORATEUR")
                    .requestMatchers(HttpMethod.GET, "/api/v1/organisations/**")
                    .authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/contacts")
                    .hasAnyRole("DIRECTION", "COLLABORATEUR")
                    .requestMatchers(HttpMethod.GET, "/api/v1/contacts/**")
                    .authenticated()
                    .anyRequest()
                    .authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(Customizer.withDefaults()));

        return http.build();
    }
}