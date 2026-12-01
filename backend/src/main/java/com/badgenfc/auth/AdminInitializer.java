package com.badgenfc.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String identifiant;
    private final String motDePasse;

    public AdminInitializer(AdminUserRepository adminUserRepository, PasswordEncoder passwordEncoder,
                            @Value("${app.admin.identifiant}") String identifiant,
                            @Value("${app.admin.mot-de-passe}") String motDePasse) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.identifiant = identifiant;
        this.motDePasse = motDePasse;
    }

    @Override
    public void run(ApplicationArguments args) {
        if(adminUserRepository.findByIdentifiant(identifiant).isPresent()) {
            log.info("Admin '{}' déjà présent, rien à créer", identifiant);
            return;
        }
        adminUserRepository.save(new AdminUser(identifiant, passwordEncoder.encode(motDePasse)));
        log.info("Admin initial '{}' créé", identifiant);
    }
}
