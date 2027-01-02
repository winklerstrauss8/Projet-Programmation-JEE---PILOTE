package iai.pilote.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String AUTHORITY_PASSWORD_CHANGE_REQUIRED =
            "PASSWORD_CHANGE_REQUIRED";

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter)
            throws Exception {

        http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authorize -> authorize
                    .requestMatchers(
                            "/api/v1/auth/login",
                            "/v3/api-docs/**",
                            "/swagger-ui/**")
                    .permitAll()
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/v1/auth/password")
                    .authenticated()
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/v1/me")
                    .authenticated()
                    .requestMatchers(
                            "/api/v1/collaborateurs",
                            "/api/v1/collaborateurs/**")
                    .access(rolesSansChangementObligatoire("DIRECTION"))
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/v1/organisations",
                            "/api/v1/organisations/**")
                    .access(rolesSansChangementObligatoire("DIRECTION"))
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/v1/organisations/**")
                    .access(authentifieSansChangementObligatoire())
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/v1/contacts")
                    .access(rolesSansChangementObligatoire("DIRECTION"))
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/v1/contacts/**")
                    .access(authentifieSansChangementObligatoire())
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/v1/notifications")
                    .access(rolesSansChangementObligatoire(
                            "DIRECTION",
                            "COLLABORATEUR"))
                    .requestMatchers(
                            HttpMethod.PUT,
                            "/api/v1/notifications/*/lecture")
                    .access(rolesSansChangementObligatoire(
                            "DIRECTION",
                            "COLLABORATEUR"))
                    .anyRequest()
                    .access(authentifieSansChangementObligatoire()))
            .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(jwt -> jwt
                            .jwtAuthenticationConverter(jwtAuthenticationConverter)));

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setExposedHeaders(List.of("Location"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }

    private AuthorizationManager<RequestAuthorizationContext>
            authentifieSansChangementObligatoire() {
        return (authenticationSupplier, context) -> {
            Authentication authentication = authenticationSupplier.get();

            return new AuthorizationDecision(
                    estSessionNormale(authentication));
        };
    }

    private AuthorizationManager<RequestAuthorizationContext>
            rolesSansChangementObligatoire(String... roles) {
        return (authenticationSupplier, context) -> {
            Authentication authentication = authenticationSupplier.get();

            boolean roleAutorise = authentication != null
                    && Arrays.stream(roles).anyMatch(role ->
                            authentication.getAuthorities().stream()
                                    .anyMatch(authority ->
                                            authority.getAuthority()
                                                    .equals("ROLE_" + role)));

            return new AuthorizationDecision(
                    estSessionNormale(authentication) && roleAutorise);
        };
    }

    private boolean estSessionNormale(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .noneMatch(authority ->
                        "ROLE_ANONYMOUS".equals(authority.getAuthority())
                                || AUTHORITY_PASSWORD_CHANGE_REQUIRED.equals(
                                        authority.getAuthority()));
    }
}
