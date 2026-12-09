package com.collector.article.moderation;

/**
 * Les trois réponses possibles du contrôle automatique (backlog US-03 et US-05).
 */
public enum Verdict {
    // Rien d'anormal : l'article sera publié.
    ACCEPTE,
    // Email ou téléphone détecté : l'article sera rejeté.
    REJETE,
    // Prix aberrant : l'article reste EN_ATTENTE pour une vérification humaine.
    SIGNALE
}