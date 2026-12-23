package com.badgenfc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;


// Active les méthodes @Scheduled (ping des flux SSE, et la purge RGPD)
@Configuration
@EnableScheduling
public class PlanificationConfig {
}
