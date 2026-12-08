package com.collector.article.repository;

import com.collector.article.model.Article;
import com.collector.article.model.StatutArticle;
// JpaRepository fournit gratuitement save, findById, findAll, deleteById, count...
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
// Optional : une "boîte" qui contient un article... ou rien. Évite les NullPointerException.
import java.util.Optional;

/**
 * Le "garde-manger" : accès aux articles en base.
 * C'est une interface : on n'écrit AUCUN code SQL, Spring Data génère l'implémentation au démarrage.
 * JpaRepository<Article, Long> = on gère des objets Article dont l'identifiant est de type Long.
 */
public interface ArticleRepository extends JpaRepository<Article, Long> {

    /**
     * Tous les articles d'un statut donné, du plus récent au plus ancien.
     * Spring lit le NOM de la méthode et génère :
     * SELECT * FROM article WHERE statut = ? ORDER BY date_creation DESC
     * Servira pour GET /articles (backlog US-02 : seulement les PUBLIE).
     */
    List<Article> findByStatutOrderByDateCreationDesc(StatutArticle statut);

    /**
     * Un article par son id ET son statut.
     * Servira pour GET /articles/{id} : un article REJETE doit répondre 404 (backlog US-06 CA3).
     * SELECT * FROM article WHERE id = ? AND statut = ?
     */
    Optional<Article> findByIdAndStatut(Long id, StatutArticle statut);
}