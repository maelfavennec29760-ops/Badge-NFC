package com.badgenfc;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

// Un PostgreSQL jetable, démarré dans Docker le temps des tests
@TestConfiguration(proxyBeanMethods = false)
public class BaseDeTestConfig {
    @Bean
    @ServiceConnection // Spring se branche dessus tout seul, à la place de l'URL de yaml
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:17-alpine");
    }
}
