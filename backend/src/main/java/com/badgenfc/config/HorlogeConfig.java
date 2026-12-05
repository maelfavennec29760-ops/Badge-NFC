package com.badgenfc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class HorlogeConfig {
    // Horloge de l'application, au fuseau de l'usine
    // Les tests pourront la remplacer par une horloge figée (Clock.fixed)
    @Bean
    public Clock horloge() {
        return Clock.system(ZoneId.of("Europe/Paris"));
    }
}
