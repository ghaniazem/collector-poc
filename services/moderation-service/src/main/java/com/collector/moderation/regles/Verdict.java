package com.collector.moderation.regles;

/**
 * Les trois réponses possibles de l'inspecteur (backlog US-03 et US-05).
 * Ce sont EXACTEMENT les mêmes noms que l'enum Verdict d'article-service :
 * c'est le "contrat" entre les deux services. Si on renomme ici, article-service ne comprend plus.
 */
public enum Verdict {

    // Rien d'anormal : article-service publiera l'article (statut PUBLIE).
    ACCEPTE,

    // Email ou téléphone détecté : article-service rejettera l'article (statut REJETE).
    REJETE,

    // Prix aberrant : article-service laissera l'article EN_ATTENTE pour un contrôle humain.
    SIGNALE
}