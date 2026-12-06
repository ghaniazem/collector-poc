package com.example.articles_jpa;

import org.junit.jupiter.api.DisplayName; // donne un nom lisible au test dans les rapports
import org.junit.jupiter.api.Test;        // marque une méthode comme "test à exécuter" (JUnit 5)
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

// AssertJ : bibliothèque de vérifications qui se lisent comme une phrase ("assert that X is equal to Y")
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests du repository : est-ce que JPA enregistre et retrouve correctement les articles ?
 */
@DataJpaTest // démarre UNIQUEMENT la couche JPA (entités + repositories) ; chaque test est annulé (rollback) à la fin
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
// ^ par défaut, @DataJpaTest cherche une base en mémoire (H2). "NONE" lui dit :
//   "ne remplace pas la base, utilise celle de application.properties" -> notre PostgreSQL sur le port 5433
class ArticleRepositoryTest {

    @Autowired // Spring "branche" ici le repository qu'il a fabriqué (injection de dépendance, version test)
    private ArticleRepository repository;

    @Test
    @DisplayName("save() enregistre un article et PostgreSQL lui attribue un id")
    void saveEnregistreUnArticle() {
        // Arrange : on prépare un article (pas encore d'id)
        Article article = new Article("Figurine Zelda 1998", "Boite d'origine", new BigDecimal("45.50"));

        // Act : on l'enregistre (INSERT), puis on le relit par son id (SELECT ... WHERE id = ?)
        Article sauvegarde = repository.save(article);
        Optional<Article> relu = repository.findById(sauvegarde.getId());
        // Optional = une "boîte" qui contient l'article... ou qui est vide s'il n'existe pas

        // Assert : on vérifie
        assertThat(sauvegarde.getId()).isNotNull();                       // la base a bien donné un id
        assertThat(relu).isPresent();                                     // la boîte n'est pas vide
        assertThat(relu.get().getTitre()).isEqualTo("Figurine Zelda 1998");
        assertThat(relu.get().getPrix()).isEqualByComparingTo("45.50");   // compare la VALEUR (45.5 == 45.50)
    }

    @Test
    @DisplayName("findByTitreContainingIgnoreCase() trouve un article par un morceau de titre, sans tenir compte des majuscules")
    void rechercheParMotCleDansLeTitre() {
        // Arrange : deux articles, un seul contient "zelda"
        repository.save(new Article("Figurine ZELDA Majora", "Rare", new BigDecimal("80.00")));
        repository.save(new Article("Carte Mario Kart", "Bon etat", new BigDecimal("5.00")));

        // Act : on cherche "zelda" en minuscules
        List<Article> resultats = repository.findByTitreContainingIgnoreCase("zelda");

        // Assert : on retrouve uniquement l'article Zelda
        assertThat(resultats)
                .extracting(Article::getTitre)          // on ne garde que les titres de la liste
                .containsExactly("Figurine ZELDA Majora"); // exactement celui-ci, et rien d'autre
    }
}