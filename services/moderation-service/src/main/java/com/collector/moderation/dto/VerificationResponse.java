package com.collector.moderation.dto;

import com.collector.moderation.regles.Decision;
import com.collector.moderation.regles.Verdict;

/**
 * La réponse de l'inspecteur : la partie SORTIE du contrat d'API.
 * Exemple de JSON renvoyé : {"verdict": "REJETE", "motif": "coordonnées interdites"}
 *
 * Pourquoi un DTO, alors que Decision a déjà les mêmes champs ?
 * Pour séparer "ce que le monde extérieur voit" (le contrat, stable) de "comment on calcule" (les règles, qui évolueront).
 * Si demain Decision gagne un champ interne (ex. le nom de la règle déclenchée), le contrat ne bouge pas.
 */
public record VerificationResponse(Verdict verdict, String motif) {

    /**
     * Méthode "de fabrique" : transforme une Decision (interne) en VerificationResponse (contrat).
     */
    public static VerificationResponse depuis(Decision decision) {
        return new VerificationResponse(decision.verdict(), decision.motif());
    }
}