package com.example.articles_jpa;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * L'"accueil" : reçoit les requêtes HTTP et les transmet au guichet (repository).
 * Version bac à sable : dans services/article-service, on ajoutera une couche "service",
 * un DTO (objet d'échange dédié) et la validation des données.
 */
@RestController            // classe qui répond à des requêtes HTTP ; ce qu'elle renvoie est converti en JSON
@RequestMapping("/articles") // toutes les routes de cette classe commencent par /articles
public class ArticleController {

    private final ArticleRepository repository; // "final" : fixé une fois pour toutes dans le constructeur

    /**
     * Injection de dépendance par constructeur :
     * on ne fait jamais "new ArticleRepository()", c'est Spring qui nous TEND le guichet qu'il a fabriqué.
     * (Avec un seul constructeur, pas besoin d'annotation @Autowired.)
     */
    public ArticleController(ArticleRepository repository) {
        this.repository = repository;
    }

    /** GET /articles : renvoie tous les articles en JSON (SELECT * FROM article). */
    @GetMapping
    public List<Article> lister() {
        return repository.findAll();
    }

    /** POST /articles : reçoit un article en JSON, l'enregistre (INSERT) et le renvoie avec son id. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // répond "201 Created" au lieu de "200 OK" : la convention REST pour une création
    public Article creer(@RequestBody Article article) { // @RequestBody : convertit le JSON reçu en objet Article
        return repository.save(article);
    }
}