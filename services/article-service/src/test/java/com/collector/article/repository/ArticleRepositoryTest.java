package com.collector.article.repository;

import com.collector.article.TestcontainersConfiguration;
import com.collector.article.model.Article;
import com.collector.article.model.StatutArticle;
import org.junit.jupiter.api.Test;
// En Spring Boot 4, @DataJpaTest est dans ce package (on l'avait vu à l'étape 2).
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests d'INTÉGRATION du garde-manger : vraies requêtes, vrai PostgreSQL 16 (Testcontainers), vrais scripts Flyway.
 * Couvre le backlog US-02 CA1 et US-06 CA3, plus la contrainte SQL "prix > 0".
 */
// @DataJpaTest : démarre seulement la partie "base de données" de Spring (JPA, Flyway, repository), pas le web.
// Chaque test est annulé (rollback) à la fin : les tests ne se polluent pas entre eux.
@DataJpaTest
// @Import : ajoute notre configuration Testcontainers -> le test utilise le PostgreSQL jetable.
@Import(TestcontainersConfiguration.class)
class ArticleRepositoryTest {

    // @Autowired : Spring injecte le vrai repository (dans les tests, on peut injecter directement dans un champ).
    @Autowired
    private ArticleRepository articleRepository;

    @Test
    void findByStatut_publie_neRenvoieQueLesArticlesPublies() {
        // GIVEN : trois articles, un dans chaque statut (backlog US-02 CA1).
        Article publie = new Article("Article publié", "Une description valide", new BigDecimal("10.00"));
        publie.publier();
        Article rejete = new Article("Article rejeté", "Appelez le 06 12 34 56 78", new BigDecimal("10.00"));
        rejete.rejeter("coordonnées interdites");
        Article enAttente = new Article("Article en attente", "Une description valide", new BigDecimal("99999.00"));
        enAttente.signaler("prix à vérifier");
        // saveAll : enregistre les trois d'un coup dans PostgreSQL.
        articleRepository.saveAll(List.of(publie, rejete, enAttente));

        // WHEN : on demande les articles publiés.
        List<Article> resultat = articleRepository.findByStatutOrderByDateCreationDesc(StatutArticle.PUBLIE);

        // THEN : seul l'article publié est renvoyé.
        // extracting : on ne garde que les titres, pour un message d'erreur lisible si le test échoue.
        assertThat(resultat).extracting(Article::getTitre).containsExactly("Article publié");
    }

    @Test
    void findByIdAndStatut_articleRejete_renvoieVide() {
        // GIVEN : un article rejeté (backlog US-06 CA3 : il ne doit jamais être visible).
        Article rejete = new Article("Article rejeté", "Écrivez-moi à a@b.fr", new BigDecimal("5.00"));
        rejete.rejeter("coordonnées interdites");
        Article enregistre = articleRepository.save(rejete);

        // WHEN + THEN : le chercher parmi les PUBLIE ne donne rien.
        assertThat(articleRepository.findByIdAndStatut(enregistre.getId(), StatutArticle.PUBLIE)).isEmpty();
    }

    @Test
    void save_prixNul_refuseParLaBase() {
        // GIVEN : un article à 0 € (on contourne volontairement la validation du DTO).
        Article gratuit = new Article("Article gratuit", "Une description valide", BigDecimal.ZERO);

        // WHEN + THEN : la contrainte CHECK (prix > 0) du script Flyway V1 le refuse.
        // saveAndFlush : force l'envoi immédiat à PostgreSQL (sinon l'INSERT pourrait attendre la fin du test).
        // C'est la "dernière ligne de défense" : même si le code Java oublie une vérification, la base protège les données.
        assertThatThrownBy(() -> articleRepository.saveAndFlush(gratuit))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}