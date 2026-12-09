package com.collector.article.dto;

import com.collector.article.model.Article;
import com.collector.article.model.StatutArticle;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * "L'assiette servie" : ce que l'API renvoie au client pour un article.
 * On choisit exactement les champs montrés (on pourrait par exemple cacher le motif aux visiteurs plus tard).
 */
public record ArticleResponse(
        Long id,
        String titre,
        String description,
        BigDecimal prix,
        StatutArticle statut,
        String motif,
        Instant dateCreation
) {

    /**
     * Méthode "de fabrique" : transforme une entité Article (côté base) en ArticleResponse (côté API).
     * "static" : on l'appelle sur le type lui-même, sans objet : ArticleResponse.depuis(article).
     */
    public static ArticleResponse depuis(Article article) {
        return new ArticleResponse(
                article.getId(),
                article.getTitre(),
                article.getDescription(),
                article.getPrix(),
                article.getStatut(),
                article.getMotif(),
                article.getDateCreation()
        );
    }
}