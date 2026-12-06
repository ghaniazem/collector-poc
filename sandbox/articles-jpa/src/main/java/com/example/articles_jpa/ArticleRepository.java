package com.example.articles_jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Le "guichet" pour les articles.
 * C'est une INTERFACE : on n'écrit AUCUN code dedans, Spring Data fabrique la classe réelle au démarrage.
 *
 * JpaRepository<Article, Long> veut dire :
 *   - Article = le type d'entité géré par ce guichet
 *   - Long    = le type de son identifiant (@Id)
 * On hérite gratuitement de : save(), findAll(), findById(), deleteById(), count()...
 */
public interface ArticleRepository extends JpaRepository<Article, Long> {

    /**
     * "Requête dérivée" : Spring lit le NOM de la méthode et en déduit le SQL !
     *   findBy          -> SELECT ... WHERE
     *   Titre           -> sur la colonne titre
     *   Containing      -> LIKE '%motCle%'
     *   IgnoreCase      -> sans tenir compte des majuscules
     * Exemple : findByTitreContainingIgnoreCase("pika") trouve "Carte Pikachu 1999".
     */
    List<Article> findByTitreContainingIgnoreCase(String motCle);
}