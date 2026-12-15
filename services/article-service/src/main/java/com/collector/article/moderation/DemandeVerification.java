package com.collector.article.moderation;

import java.math.BigDecimal;

/**
 * Le formulaire ENVOYÉ à moderation-service : la partie "entrée" du contrat d'API.
 * Mêmes noms de champs que VerificationRequest côté moderation-service : titre, description, prix.
 * Jackson le transforme en JSON : {"titre": "...", "description": "...", "prix": 120.00}
 */
public record DemandeVerification(String titre, String description, BigDecimal prix) {
}