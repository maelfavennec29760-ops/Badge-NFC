package com.badgenfc.timeclock;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Duration;
import java.time.LocalTime;
import java.time.ZoneId;

// Régles de calcul des pointages, lues dans application.yaml (section app.pointage)
@ConfigurationProperties(prefix = "app.pointage")
public record ReglePointage(
        Duration seuilOubli,
        ZoneId fuseau,
        @DateTimeFormat(pattern = "HH:mm") LocalTime debutJournee,
        Duration fenetreRetard,
        Duration toleranceRetard,
        Duration dureeJour,
        Duration dureeSemaine
        ) {
}
