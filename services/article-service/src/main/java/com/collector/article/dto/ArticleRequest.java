package com.collector.article.dto;

// Annotations de validation (Jakarta Bean Validation), fournies par la dépendance "Validation".
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Le "bon de commande" : les données qu'un vendeur envoie pour mettre un article en vente (POST /articles).
 *
 * "record" (Java 16+) = une classe toute simple qui ne fait que transporter des données.
 * Java génère tout seul : le constructeur, les accesseurs titre(), description(), prix(), equals, hashCode, toString.
 * Un record est immuable : une fois créé, on ne peut plus modifier ses valeurs.
 *
 * Il n'y a volontairement NI id NI statut : le client ne peut pas les choisir.
 */
public record ArticleRequest(

        // @NotBlank : refuse null, "" et "   " (que des espaces). Le message s'affichera dans l'erreur 400.
        @NotBlank(message = "le titre est obligatoire")
        // @Size : longueur entre 3 et 100 caractères (règle du backlog US-01 CA1, et VARCHAR(100) en base).
        @Size(min = 3, max = 100, message = "le titre doit contenir entre 3 et 100 caractères")
        String titre,

        @NotBlank(message = "la description est obligatoire")
        @Size(min = 10, max = 2000, message = "la description doit contenir entre 10 et 2000 caractères")
        String description,

        // @NotNull : le prix doit être présent (pour un nombre, @NotBlank n'a pas de sens).
        @NotNull(message = "le prix est obligatoire")
        // @DecimalMin("0.01") : prix strictement positif, au minimum 1 centime (backlog US-01 CA3).
        @DecimalMin(value = "0.01", message = "le prix doit être supérieur à 0")
        // @Digits : 8 chiffres avant la virgule et 2 après au maximum, comme NUMERIC(10,2) en base.
        @Digits(integer = 8, fraction = 2, message = "le prix doit avoir au plus 8 chiffres et 2 décimales")
        BigDecimal prix
) {
}