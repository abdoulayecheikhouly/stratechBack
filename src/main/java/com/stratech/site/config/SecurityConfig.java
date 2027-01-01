package com.stratech.site.config;

import com.stratech.site.security.RateLimitFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfFilter;

/**
 * Session côté serveur avec cookie HttpOnly et jeton CSRF : le frontend est servi sur la même origine,
 * aucun jeton d'accès n'est donc lisible par du JavaScript.
 */
@Configuration
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";
    private static final String EDITOR = "EDITOR";
    private static final String SALES = "SALES";

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http, SecurityContextRepository contextRepository) throws Exception {
        return http
                .csrf(csrf -> csrf.spa())
                .securityContext(context -> context.securityContextRepository(contextRepository))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/api/v1/admin/quotes/**").hasAnyRole(ADMIN, SALES)
                        .requestMatchers("/api/v1/admin/products/**", "/api/v1/admin/categories/**",
                                "/api/v1/admin/pages/**", "/api/v1/admin/media/**").hasAnyRole(ADMIN, EDITOR)
                        .requestMatchers("/api/v1/admin/settings/**", "/api/v1/admin/users/**").hasRole(ADMIN)
                        .requestMatchers("/api/v1/admin/dashboard").authenticated()
                        .requestMatchers("/api/v1/admin/**").denyAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/categories", "/api/v1/products",
                                "/api/v1/products/*", "/api/v1/pages/*", "/api/v1/site", "/api/v1/auth/me", "/media/**", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/quotes", "/api/v1/auth/login").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().denyAll())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .logout(logout -> logout
                        .logoutUrl("/api/v1/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                .addFilterBefore(new RateLimitFilter(), CsrfFilter.class)
                .build();
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
