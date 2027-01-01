package com.stratech.site.web;

import com.stratech.site.dto.CurrentUserResponse;
import com.stratech.site.dto.LoginRequest;
import com.stratech.site.security.AdminPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** La déconnexion (POST /api/v1/auth/logout) est gérée par Spring Security. */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository contextRepository;

    public AuthController(AuthenticationManager authenticationManager, SecurityContextRepository contextRepository) {
        this.authenticationManager = authenticationManager;
        this.contextRepository = contextRepository;
    }

    @PostMapping("/login")
    CurrentUserResponse login(@Valid @RequestBody LoginRequest credentials, HttpServletRequest request,
                              HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(credentials.email(), credentials.password()));

        // Nouvel identifiant de session à la connexion, contre la fixation de session.
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, request, response);

        return CurrentUserResponse.of((AdminPrincipal) authentication.getPrincipal());
    }

    /** 204 quand personne n'est connecté : ce n'est pas une erreur pour le site public. */
    @GetMapping("/me")
    ResponseEntity<CurrentUserResponse> me(@AuthenticationPrincipal AdminPrincipal principal) {
        return principal == null
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(CurrentUserResponse.of(principal));
    }
}
