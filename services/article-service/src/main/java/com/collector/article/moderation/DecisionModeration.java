package com.collector.article.moderation;

/**
 * La réponse complète du contrôle : le verdict et, si besoin, la raison.
 * Exemple : new DecisionModeration(Verdict.REJETE, "coordonnées interdites")
 */
public record DecisionModeration(Verdict verdict, String motif) {

    /**
     * Petit raccourci pour le cas le plus courant : tout va bien, pas de motif.
     */
    public static DecisionModeration acceptee() {
        return new DecisionModeration(Verdict.ACCEPTE, null);
    }
}