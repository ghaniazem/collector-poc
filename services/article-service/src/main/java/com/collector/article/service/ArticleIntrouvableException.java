package com.collector.article.service;

/**
 * Erreur "métier" levée quand on demande un article qui n'existe pas (ou qui n'est pas publié).
 * Au morceau 5, le contrôleur la transformera en réponse HTTP 404 (backlog US-06 CA2 et CA3).
 *
 * "extends RuntimeException" : exception "non vérifiée", Java n'oblige pas à l'écrire dans chaque signature.
 */
public class ArticleIntrouvableException extends RuntimeException {

    public ArticleIntrouvableException(Long id) {
        // super(...) appelle le constructeur de RuntimeException avec le message d'erreur.
        super("Article " + id + " introuvable");
    }
}