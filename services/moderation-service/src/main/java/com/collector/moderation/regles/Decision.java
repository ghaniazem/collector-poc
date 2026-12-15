package com.collector.moderation.regles;

/**
 * La réponse complète de l'inspecteur : le verdict et, si besoin, la raison (le "motif").
 *
 * "record" : une petite classe qui ne fait que transporter des données, immuable
 * (Java génère le constructeur, verdict(), motif(), equals, hashCode, toString).
 *
 * Exemple : new Decision(Verdict.REJETE, "coordonnées interdites")
 */
public record Decision(Verdict verdict, String motif) {

    // Les motifs sont des constantes : on les écrit une seule fois, et les tests les réutilisent.
    // "static final" = une seule valeur, partagée, qui ne change jamais.
    public static final String MOTIF_COORDONNEES = "coordonnées interdites";
    public static final String MOTIF_PRIX = "prix à vérifier";

    /** Raccourci : tout va bien, pas de motif. */
    public static Decision acceptee() {
        return new Decision(Verdict.ACCEPTE, null);
    }

    /** Raccourci : annonce rejetée car elle contient un email ou un téléphone (US-03). */
    public static Decision rejeteeCoordonnees() {
        return new Decision(Verdict.REJETE, MOTIF_COORDONNEES);
    }

    /** Raccourci : annonce signalée car le prix est aberrant (US-05). */
    public static Decision signaleePrix() {
        return new Decision(Verdict.SIGNALE, MOTIF_PRIX);
    }
}