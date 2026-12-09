package com.collector.article.service;

import com.collector.article.dto.ArticleRequest;
import com.collector.article.dto.ArticleResponse;
import com.collector.article.model.Article;
import com.collector.article.model.StatutArticle;
import com.collector.article.moderation.DecisionModeration;
import com.collector.article.moderation.ModerationClient;
import com.collector.article.repository.ArticleRepository;
// @Service : variante de @Component qui dit "cette classe contient la logique métier".
import org.springframework.stereotype.Service;
// @Transactional : "tout ou rien" avec la base de données.
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Le "chef" : toutes les règles métier sur les articles sont ici, et seulement ici.
 * Il ne connaît ni HTTP ni JSON (c'est le rôle du contrôleur) ni SQL (c'est le rôle du repository).
 */
@Service
public class ArticleService {

    // "final" : ces dépendances sont données une fois pour toutes, à la construction, et ne changent plus.
    private final ArticleRepository articleRepository;
    private final ModerationClient moderationClient;

    /**
     * Injection par constructeur : au démarrage, Spring voit que ce constructeur demande un ArticleRepository
     * et un ModerationClient ; il les crée (ou les retrouve) et les passe ici automatiquement.
     * (Pas besoin de @Autowired quand il n'y a qu'un seul constructeur.)
     * Avantage pour les tests : on pourra appeler ce constructeur nous-mêmes avec des faux objets Mockito.
     */
    public ArticleService(ArticleRepository articleRepository, ModerationClient moderationClient) {
        this.articleRepository = articleRepository;
        this.moderationClient = moderationClient;
    }

    /**
     * Mettre un article en vente (backlog US-01), avec contrôle automatique (US-03, US-05).
     *
     * @Transactional : l'enregistrement et le changement de statut forment un tout.
     * Si une erreur survient au milieu, rien n'est gardé en base.
     */
    @Transactional
    public ArticleResponse creer(ArticleRequest requete) {
        // 1. On fabrique l'entité à partir du bon de commande. Le constructeur met le statut EN_ATTENTE.
        Article article = new Article(requete.titre(), requete.description(), requete.prix());

        // 2. On fait contrôler l'annonce par la modération (provisoire pour l'instant).
        DecisionModeration decision = moderationClient.verifier(
                requete.titre(), requete.description(), requete.prix());

        // 3. On applique la décision. "switch" avec "->" (Java 14+) : un cas par valeur de l'enum.
        switch (decision.verdict()) {
            case ACCEPTE -> article.publier();
            case REJETE -> article.rejeter(decision.motif());
            case SIGNALE -> article.signaler(decision.motif());
        }

        // 4. On enregistre. save() renvoie l'article avec son id calculé par PostgreSQL.
        Article enregistre = articleRepository.save(article);

        // 5. On renvoie l'"assiette" (DTO), jamais l'entité elle-même.
        return ArticleResponse.depuis(enregistre);
    }

    /**
     * Liste des articles visibles par tous : uniquement les PUBLIE, du plus récent au plus ancien (backlog US-02).
     *
     * readOnly = true : on prévient la base qu'on ne fera que lire (petite optimisation, et intention claire).
     */
    @Transactional(readOnly = true)
    public List<ArticleResponse> listerPublies() {
        return articleRepository.findByStatutOrderByDateCreationDesc(StatutArticle.PUBLIE)
                // stream() : on parcourt la liste comme sur un tapis roulant...
                .stream()
                // ...map : chaque Article est transformé en ArticleResponse (ArticleResponse::depuis = "appelle depuis(article)")...
                .map(ArticleResponse::depuis)
                // ...toList : on remet le tout dans une liste.
                .toList();
    }

    /**
     * Détail d'un article publié (backlog US-06).
     * Un article inexistant OU non publié donne la même erreur : on ne révèle pas les annonces rejetées.
     */
    @Transactional(readOnly = true)
    public ArticleResponse trouverPublie(Long id) {
        return articleRepository.findByIdAndStatut(id, StatutArticle.PUBLIE)
                // Si la "boîte" Optional contient un article, on le transforme en DTO...
                .map(ArticleResponse::depuis)
                // ...sinon, on lève l'exception (qui deviendra une 404 au morceau 5).
                .orElseThrow(() -> new ArticleIntrouvableException(id));
    }
}