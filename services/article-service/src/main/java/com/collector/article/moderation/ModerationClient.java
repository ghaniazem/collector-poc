package com.collector.article.moderation;

import java.math.BigDecimal;

/**
 * La "prise électrique standard" : ce que le service attend d'un contrôleur d'annonces.
 * Le service ne sait PAS qui fait le contrôle : une classe provisoire aujourd'hui,
 * un appel HTTP vers moderation-service à l'étape 4.
 * C'est aussi ce qui permettra à Mockito de remplacer la modération par un faux dans les tests (morceau 6).
 */
public interface ModerationClient {

    /**
     * Analyse une annonce et renvoie une décision.
     */
    DecisionModeration verifier(String titre, String description, BigDecimal prix);
}