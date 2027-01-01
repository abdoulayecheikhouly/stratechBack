package com.stratech.site.service;

import com.stratech.site.domain.AdminUser;
import com.stratech.site.domain.enums.Role;
import com.stratech.site.dto.UserRequest;
import com.stratech.site.dto.UserResponse;
import com.stratech.site.exception.ConflictException;
import com.stratech.site.exception.InvalidRequestException;
import com.stratech.site.exception.NotFoundException;
import com.stratech.site.repository.AdminUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final AdminUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(AdminUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserResponse> list() {
        return users.findAllByOrderByFullNameAsc().stream().map(UserResponse::of).toList();
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        if (request.password() == null) {
            throw new InvalidRequestException("Choisissez un mot de passe de 12 à 72 caractères.");
        }
        AdminUser user = new AdminUser();
        apply(user, request);
        return UserResponse.of(users.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        AdminUser user = users.findById(id).orElseThrow(() -> new NotFoundException("Ce compte n'existe pas."));
        boolean losesAdmin = user.getRole() == Role.ADMIN && user.isEnabled()
                && (request.role() != Role.ADMIN || !request.enabled());
        if (losesAdmin && users.countByRoleAndEnabledTrue(Role.ADMIN) == 1) {
            throw new ConflictException("Gardez au moins un administrateur actif.");
        }
        apply(user, request);
        return UserResponse.of(user);
    }

    private void apply(AdminUser user, UserRequest request) {
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        users.findByEmailIgnoreCase(email)
                .filter(other -> !Objects.equals(other.getId(), user.getId()))
                .ifPresent(other -> {
                    throw new ConflictException("Un compte utilise déjà cet e-mail.");
                });
        user.update(email, request.fullName().strip(), request.role(), request.enabled());
        if (request.password() != null) {
            user.changePassword(passwordEncoder.encode(request.password()));
        }
    }
}
