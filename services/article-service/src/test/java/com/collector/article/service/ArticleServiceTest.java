package com.collector.article.service;

import com.collector.article.dto.ArticleRequest;
import com.collector.article.dto.ArticleResponse;
import com.collector.article.model.Article;
import com.collector.article.model.StatutArticle;
import com.collector.article.moderation.DecisionModeration;
import com.collector.article.moderation.ModerationClient;
import com.collector.article.moderation.Verdict;
import com.collector.article.repository.ArticleRepository;
// @Test : marque une méthode comme test JUnit 5.
import org.junit.jupiter.api.Test;
// @ExtendWith : branche une extension sur JUnit ; ici celle de Mockito, qui crée les @Mock et @InjectMocks.
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

// AssertJ : assertions lisibles comme une phrase : assertThat(x).isEqualTo(y).
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
// any(...) : "n'importe quel objet de ce type".
import static org.mockito.ArgumentMatchers.any;
// when, verify, never : le vocabulaire de Mockito.
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests UNITAIRES du chef : règles métier de ArticleService, sans base ni Spring (très rapides).
 * Couvre le backlog US-01 CA1, US-03, US-06 CA2.
 */
@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    // Doublure du garde-manger : ne parle à aucune base.
    @Mock
    private ArticleRepository articleRepository;

    // Doublure de la modération : on lui dicte son verdict.
    @Mock
    private ModerationClient moderationClient;

    // Le VRAI service, construit avec les deux doublures ci-dessus.
    @InjectMocks
    private ArticleService articleService;

    // Une annonce valide réutilisée par les tests.
    private final ArticleRequest requete = new ArticleRequest(
            "Carte Pikachu 1999", "Carte holographique en très bon état", new BigDecimal("120.00"));

    @Test
    void creer_moderationAccepte_articlePublieEtEnregistre() {
        // GIVEN : la modération accepte...
        when(moderationClient.verifier(any(), any(), any())).thenReturn(DecisionModeration.acceptee());
        // ...et le repository renvoie l'article qu'on lui donne (thenAnswer : on renvoie l'argument reçu).
        when(articleRepository.save(any(Article.class))).thenAnswer(appel -> appel.getArgument(0));

        // WHEN : on met l'article en vente.
        ArticleResponse reponse = articleService.creer(requete);

        // THEN : il est publié, sans motif, avec les bonnes données...
        assertThat(reponse.statut()).isEqualTo(StatutArticle.PUBLIE);
        assertThat(reponse.motif()).isNull();
        assertThat(reponse.titre()).isEqualTo("Carte Pikachu 1999");
        // ...et il a bien été enregistré une fois.
        verify(articleRepository).save(any(Article.class));
    }

    @Test
    void creer_moderationRejette_articleRejeteAvecMotif() {
        // GIVEN : la modération détecte des coordonnées (backlog US-03).
        when(moderationClient.verifier(any(), any(), any()))
                .thenReturn(new DecisionModeration(Verdict.REJETE, "coordonnées interdites"));
        when(articleRepository.save(any(Article.class))).thenAnswer(appel -> appel.getArgument(0));

        // WHEN
        ArticleResponse reponse = articleService.creer(requete);

        // THEN : l'article est rejeté, avec la raison.
        assertThat(reponse.statut()).isEqualTo(StatutArticle.REJETE);
        assertThat(reponse.motif()).isEqualTo("coordonnées interdites");
    }

    @Test
    void trouverPublie_idInconnu_leveArticleIntrouvable() {
        // GIVEN : le repository ne trouve rien pour l'id 999 (Optional.empty() = boîte vide).
        when(articleRepository.findByIdAndStatut(999L, StatutArticle.PUBLIE)).thenReturn(Optional.empty());

        // WHEN + THEN : l'appel doit lever ArticleIntrouvableException avec un message clair (backlog US-06 CA2).
        assertThatThrownBy(() -> articleService.trouverPublie(999L))
                .isInstanceOf(ArticleIntrouvableException.class)
                .hasMessageContaining("999");

        // Et on n'a rien enregistré par erreur.
        verify(articleRepository, never()).save(any());
    }

    @Test
    void creer_moderationSignale_articleEnAttenteAvecMotif() {
        // GIVEN : la modération signale un prix aberrant (backlog US-05 CA1)...
        when(moderationClient.verifier(any(), any(), any()))
                .thenReturn(new DecisionModeration(Verdict.SIGNALE, "prix à vérifier"));
        // ...et le repository renvoie l'article qu'on lui donne.
        when(articleRepository.save(any(Article.class))).thenAnswer(appel -> appel.getArgument(0));

        // WHEN
        ArticleResponse reponse = articleService.creer(requete);

        // THEN : l'article n'est PAS publié : il attend une vérification humaine, avec la raison.
        assertThat(reponse.statut()).isEqualTo(StatutArticle.EN_ATTENTE);
        assertThat(reponse.motif()).isEqualTo("prix à vérifier");
    }
}