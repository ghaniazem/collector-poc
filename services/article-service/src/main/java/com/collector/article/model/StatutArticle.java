// Le package indique le dossier du fichier : com/collector/article/model.
package com.collector.article.model;

/**
 * Les trois états possibles d'un article (voir le schéma du backlog).
 * Un "enum" est une liste FERMÉE de valeurs : le compilateur refuse toute autre valeur,
 * donc impossible d'écrire "PUBLIEE" ou "publie" par erreur.
 */
public enum StatutArticle {
    // L'article vient d'être créé, il attend le contrôle automatique (ou une vérification humaine si prix aberrant).
    EN_ATTENTE,
    // Le contrôle est passé : l'article est visible par tous via GET /articles.
    PUBLIE,
    // Le contrôle a échoué (email ou téléphone dans la description) : l'article n'est jamais montré.
    REJETE
}