package com.collector.article.moderation;

// @Component : Spring crée UN objet de cette classe au démarrage et le "branche" partout où on demande un ModerationClient.
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Appareil provisoire branché sur la prise ModerationClient : il accepte toutes les annonces.
 * TEMPORAIRE : sera remplacé à l'étape 4 par un client HTTP qui appelle moderation-service.
 * Il permet dès maintenant de voir des articles PUBLIE dans GET /articles.
 */
@Component
public class ModerationProvisoire implements ModerationClient {

    // @Override : on indique au compilateur qu'on écrit la méthode promise par l'interface
    // (s'il y a une faute de frappe dans le nom, il refusera de compiler).
    @Override
    public DecisionModeration verifier(String titre, String description, BigDecimal prix) {
        return DecisionModeration.acceptee();
    }
}