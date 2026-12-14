package com.collector.article.web;

import com.collector.article.dto.ArticleResponse;
import com.collector.article.model.StatutArticle;
import com.collector.article.service.ArticleIntrouvableException;
import com.collector.article.service.ArticleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
// En Spring Boot 4, @WebMvcTest est dans ce package.
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
// @MockitoBean : place une doublure Mockito dans le contexte Spring, à la place du vrai bean.
import org.springframework.test.context.bean.override.mockito.MockitoBean;
// MockMvc : le "client mystère" qui envoie de fausses requêtes HTTP.
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
// Construire les requêtes : post(...), get(...).
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
// Vérifier les réponses : status(), header(), jsonPath().
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.endsWith;

/**
 * Tests de la couche WEB : codes HTTP, JSON, validation et gestion des erreurs.
 * Le service est une doublure : on teste uniquement le "serveur" et le "service réclamations".
 * Couvre le backlog US-01 CA1, US-01 CA2, US-06 CA2.
 */
// @WebMvcTest : démarre seulement la couche web (ArticleController + GestionnaireErreurs), sans base ni serveur réel.
@WebMvcTest(ArticleController.class)
class ArticleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // La doublure du chef, injectée dans le contrôleur à la place du vrai ArticleService.
    @MockitoBean
    private ArticleService articleService;

    @Test
    void creer_annonceValide_renvoie201AvecLocation() throws Exception {
        // GIVEN : le chef renverra cet article créé avec l'id 1.
        when(articleService.creer(any())).thenReturn(new ArticleResponse(
                1L, "Carte Pikachu 1999", "Carte holographique en très bon état",
                new BigDecimal("120.00"), StatutArticle.PUBLIE, null, Instant.now()));

        // Le JSON envoyé. """ ... """ = "bloc de texte" Java : une chaîne sur plusieurs lignes, sans échapper les guillemets.
        String json = """
                {"titre":"Carte Pikachu 1999","description":"Carte holographique en très bon état","prix":120.00}
                """;

        // WHEN : POST /articles avec ce JSON...
        mockMvc.perform(post("/articles").contentType(MediaType.APPLICATION_JSON).content(json))
                // THEN : 201 Created (backlog US-01 CA1)...
                .andExpect(status().isCreated())
                // ...en-tête Location qui finit par /articles/1...
                .andExpect(header().string("Location", endsWith("/articles/1")))
                // ...et le JSON contient l'id et le statut. "$" = la racine du JSON.
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.statut").value("PUBLIE"));
    }

    @Test
    void creer_sansTitre_renvoie400SansAppelerLeService() throws Exception {
        // GIVEN : une annonce sans titre (backlog US-01 CA2).
        String json = """
                {"description":"Une description sans titre","prix":10}
                """;

        // WHEN
        mockMvc.perform(post("/articles").contentType(MediaType.APPLICATION_JSON).content(json))
                // THEN : 400, au format ProblemDetail, avec le champ "titre" dans la liste des erreurs.
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Données invalides"))
                .andExpect(jsonPath("$.erreurs.titre").exists());

        // Et surtout : la requête invalide n'est jamais arrivée jusqu'au chef (rien n'est enregistré).
        verify(articleService, never()).creer(any());
    }

    @Test
    void trouverPublie_idInconnu_renvoie404() throws Exception {
        // GIVEN : le chef lève l'exception "introuvable" pour l'id 999.
        when(articleService.trouverPublie(999L)).thenThrow(new ArticleIntrouvableException(999L));

        // WHEN + THEN : le guichet des erreurs la transforme en 404 (backlog US-06 CA2).
        mockMvc.perform(get("/articles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Article introuvable"))
                .andExpect(jsonPath("$.status").value(404));
    }
}