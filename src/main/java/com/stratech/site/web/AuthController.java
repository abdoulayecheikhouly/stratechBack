package com.stratech.site.web;

import com.stratech.site.repository.AdminUserRepository;
import com.stratech.site.exception.InvalidRequestException;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;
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

    private final AdminUserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(AuthenticationManager authenticationManager, SecurityContextRepository contextRepository,
                          AdminUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.contextRepository = contextRepository;
    }

    record ActivationRequired(boolean passwordChangeRequired) {}

    @PostMapping("/login")
    Object login(@Valid @RequestBody LoginRequest credentials, HttpServletRequest request,
                              HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(credentials.email(), credentials.password()));

        AdminPrincipal principal = (AdminPrincipal) authentication.getPrincipal();
        if (principal.activationHash() != null) {
            // Aucune session authentifiée avant la consommation atomique du code.
            String next = credentials.newPassword();
            if (next == null) {
                return new ActivationRequired(true);
            }
            String code = credentials.activationCode();
            if (code == null || code.length() > 64 || !encoder.matches(code, principal.activationHash())) {
                throw new InvalidRequestException("Code d’activation incorrect.");
            }
            if (next.isBlank() || next.length() < 12 || next.getBytes(StandardCharsets.UTF_8).length > 72
                    || next.equals(credentials.password()) || next.equals(code)) {
                throw new InvalidRequestException("Choisissez un nouveau mot de passe de 12 caractères minimum et 72 octets maximum.");
            }
            if (users.activate(principal.id(), encoder.encode(next), principal.activationHash(), principal.passwordHash()) != 1) {
                throw new InvalidRequestException("Activation expirée. Reconnectez-vous.");
            }
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(principal.email(), next));
        }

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
