package com.badgenfc.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Period;

// Durées de conservation des données, lues dans application.yaml (section app.purge)
@ConfigurationProperties(prefix = "app.purge")
public record ReglePurge(Period journal, Period pointages) {
}
