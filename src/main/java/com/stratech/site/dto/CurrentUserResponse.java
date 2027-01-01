package com.stratech.site.dto;

import com.stratech.site.domain.enums.Role;
import com.stratech.site.security.AdminPrincipal;

public record CurrentUserResponse(Long id, String fullName, String email, Role role) {

    public static CurrentUserResponse of(AdminPrincipal principal) {
        return new CurrentUserResponse(principal.id(), principal.fullName(), principal.email(), principal.role());
    }
}
