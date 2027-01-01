package com.stratech.site.dto;

import com.stratech.site.domain.AdminUser;
import com.stratech.site.domain.enums.Role;

public record UserResponse(Long id, String fullName, String email, Role role, boolean enabled) {

    public static UserResponse of(AdminUser user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.isEnabled());
    }
}
