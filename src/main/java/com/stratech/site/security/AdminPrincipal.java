package com.stratech.site.security;

import com.stratech.site.domain.AdminUser;
import com.stratech.site.domain.enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public record AdminPrincipal(Long id, String email, String fullName, String passwordHash, Role role, boolean enabled, boolean passwordChangeRequired)
        implements UserDetails {

    static AdminPrincipal of(AdminUser user) {
        return new AdminPrincipal(user.getId(), user.getEmail(), user.getFullName(), user.getPasswordHash(),
                user.getRole(), user.isEnabled(), user.isPasswordChangeRequired());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
