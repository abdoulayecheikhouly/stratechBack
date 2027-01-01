package com.stratech.site.repository;

import com.stratech.site.domain.AdminUser;
import com.stratech.site.domain.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

    Optional<AdminUser> findByEmailIgnoreCase(String email);

    List<AdminUser> findAllByOrderByFullNameAsc();

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(value = "update admin_user set password_hash = ?2, activation_hash = null, password_change_required = false, updated_at = CURRENT_TIMESTAMP " +
            "where id = ?1 and password_change_required = true and password_hash = ?3 and enabled = true", nativeQuery = true)
    int replaceTemporaryPassword(Long id, String newHash, String temporaryHash);

    long countByRoleAndEnabledTrue(Role role);
}
