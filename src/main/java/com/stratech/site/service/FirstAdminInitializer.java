package com.stratech.site.service;

import com.stratech.site.config.StratechProperties;
import com.stratech.site.domain.enums.Role;
import com.stratech.site.dto.UserRequest;
import com.stratech.site.repository.AdminUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Crée le premier compte à partir de ADMIN_EMAIL et ADMIN_PASSWORD. Aucun mot de passe par défaut n'existe. */
@Component
public class FirstAdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(FirstAdminInitializer.class);

    private final AdminUserRepository users;
    private final UserService service;
    private final StratechProperties.Admin admin;

    public FirstAdminInitializer(AdminUserRepository users, UserService service, StratechProperties properties) {
        this.users = users;
        this.service = service;
        this.admin = properties.admin();
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        if (admin.email().isBlank() || admin.password().length() < 12) {
            log.warn("Aucun administrateur : définissez ADMIN_EMAIL et ADMIN_PASSWORD (12 caractères minimum).");
            return;
        }
        service.create(new UserRequest(admin.fullName(), admin.email(), Role.ADMIN, true, admin.password()));
        log.info("Premier compte administrateur créé");
    }
}
