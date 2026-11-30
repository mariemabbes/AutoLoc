package tn.esprit.autoloc;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Q16 – Anomalie résolue : ce test @SpringBootTest requiert une base MySQL active.
 * Il est désactivé pour permettre aux tests unitaires (Mockito) de tourner
 * sans infrastructure.  Réactiver uniquement en environnement d'intégration.
 */
@Disabled("Q16 – Test d'intégration désactivé : nécessite une base MySQL (exécuter en env CI/CD)")
@SpringBootTest
class AutolocApiApplicationTests {

    @Test
    void contextLoads() {
    }
}
