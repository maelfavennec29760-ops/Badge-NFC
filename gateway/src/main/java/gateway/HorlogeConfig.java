package gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

// L'heure vient d'ici : les tests peuvent ainsi simuler un autre jour
@Configuration
public class HorlogeConfig {
    @Bean
    public Clock horloge() {
        return Clock.system(ZoneId.of("Europe/Paris"));
    }
}
