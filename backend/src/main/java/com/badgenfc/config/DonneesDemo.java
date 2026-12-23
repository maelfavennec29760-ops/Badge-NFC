package com.badgenfc.config;

import com.badgenfc.user.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;

@Component
@Profile("demo")
public class DonneesDemo implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DonneesDemo.class);

    private final UtilisateurRepository utilisateurRepository;
    private final DataSource dataSource;

    public DonneesDemo(UtilisateurRepository utilisateurRepository, DataSource dateSource) {
        this.utilisateurRepository = utilisateurRepository;
        this.dataSource = dateSource;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (utilisateurRepository.count() > 0) {
            log.info("Des salariés existent déjà, données de démo ignorées");
            return;
        }
        var script = new ResourceDatabasePopulator(new ClassPathResource("demo/donnees-demo.sql"), new ClassPathResource("demo/historique-demo.sql"));
        script.setSqlScriptEncoding("UTF-8");
        script.execute(dataSource);
        log.info("Données de démo chargées");
    }
}
