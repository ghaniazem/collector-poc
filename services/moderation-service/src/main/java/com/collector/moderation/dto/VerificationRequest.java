package com.collector.moderation.dto;

// Annotations de validation (dépendance "Validation") : les mêmes règles que dans article-service.
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Le "formulaire officiel" que reçoit l'inspecteur : la partie ENTRÉE du contrat d'API.
 * article-service envoie exactement ces 3 champs : {"titre": ..., "description": ..., "prix": ...}
 *
 * Pourquoi revalider ici, alors qu'article-service valide déjà ?
 * Parce qu'un service ne fait jamais confiance à son appelant (principe "zéro confiance") :
 * demain, un autre service, ou un attaquant sur le réseau, pourrait appeler moderation-service directement.
 * Et la limite de 2000 caractères protège aussi les regex contre les textes géants (ReDoS).
 */
public record VerificationRequest(

        // @NotBlank : refuse null, "" et "   ". @Size : entre 3 et 100 caractères.
        @NotBlank(message = "le titre est obligatoire")
        @Size(min = 3, max = 100, message = "le titre doit contenir entre 3 et 100 caractères")
        String titre,

        @NotBlank(message = "la description est obligatoire")
        @Size(min = 10, max = 2000, message = "la description doit contenir entre 10 et 2000 caractères")
        String description,

        // @NotNull : le prix doit être présent. @DecimalMin("0.01") : au moins 1 centime.
        // @Digits : 8 chiffres avant la virgule et 2 après, au maximum.
        @NotNull(message = "le prix est obligatoire")
        @DecimalMin(value = "0.01", message = "le prix doit être supérieur à 0")
        @Digits(integer = 8, fraction = 2, message = "le prix doit avoir au plus 8 chiffres et 2 décimales")
        BigDecimal prix
) {
}