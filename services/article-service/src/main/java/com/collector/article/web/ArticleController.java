package com.collector.article.web;

import com.collector.article.dto.ArticleRequest;
import com.collector.article.dto.ArticleResponse;
import com.collector.article.service.ArticleService;
// @Valid : déclenche la vérification des annotations (@NotBlank, @Size...) de ArticleRequest.
import jakarta.validation.Valid;
// ResponseEntity : la réponse HTTP complète (code + en-têtes + corps). Utile pour renvoyer 201 et Location.
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
// Outil qui construit une URL à partir de la requête en cours (http://localhost:8080/articles + /{id}).
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Le "serveur" du restaurant : traduit HTTP <-> Java, et rien d'autre.
 */
// @RestController : cette classe répond à des requêtes HTTP, et ce que renvoient ses méthodes est converti en JSON.
@RestController
// @RequestMapping : toutes les URL de cette classe commencent par /articles.
@RequestMapping("/articles")
public class ArticleController {

    // Le chef, reçu par injection par constructeur (comme dans le service).
    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /**
     * POST /articles : mettre un article en vente (backlog US-01).
     *
     * @RequestBody : le JSON du corps de la requête est converti en ArticleRequest (par la bibliothèque Jackson).
     * @Valid : AVANT d'entrer dans la méthode, Spring vérifie les règles de ArticleRequest.
     *          Si une règle échoue, la méthode n'est même pas appelée : Spring lève MethodArgumentNotValidException
     *          (que notre guichet transformera en 400).
     */
    @PostMapping
    public ResponseEntity<ArticleResponse> creer(@Valid @RequestBody ArticleRequest requete) {
        // Le chef crée l'article et renvoie l'assiette.
        ArticleResponse cree = articleService.creer(requete);

        // On construit l'adresse du nouvel article : URL actuelle (/articles) + "/{id}" -> /articles/1
        URI adresse = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cree.id())
                .toUri();

        // 201 Created + en-tête Location: http://localhost:8080/articles/1 + l'article en JSON (backlog US-01 CA1).
        return ResponseEntity.created(adresse).body(cree);
    }

    /**
     * GET /articles : liste des articles publiés (backlog US-02).
     * Renvoyer directement une List = code 200 automatique.
     */
    @GetMapping
    public List<ArticleResponse> listerPublies() {
        return articleService.listerPublies();
    }

    /**
     * GET /articles/{id} : détail d'un article publié (backlog US-06).
     * @PathVariable : récupère le {id} de l'URL (/articles/42 -> id = 42).
     * Si l'article n'existe pas, le service lève ArticleIntrouvableException -> 404 grâce au guichet.
     */
    @GetMapping("/{id}")
    public ArticleResponse trouverPublie(@PathVariable Long id) {
        return articleService.trouverPublie(id);
    }
}