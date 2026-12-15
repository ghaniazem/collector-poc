package com.collector.moderation.regles;

// @Test : "cette méthode est un test". @DisplayName : un nom lisible dans le rapport.
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
// @ParameterizedTest + @ValueSource : UN test exécuté plusieurs fois, une fois par valeur de la liste.
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

// assertThat (AssertJ) : "vérifie que..." ; se lit presque comme une phrase.
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires des règles de modération (backlog US-03 et US-05).
 * Pas de @SpringBootTest : on fabrique l'analyseur avec "new", le test dure quelques millisecondes.
 */
class AnalyseurAnnonceTest {

    // Un prix "normal" et un analyseur réglé comme en production (seuil 50 000 €).
    private static final BigDecimal PRIX_NORMAL = new BigDecimal("120.00");
    private final AnalyseurAnnonce analyseur = new AnalyseurAnnonce(new BigDecimal("50000"));

    // ---------- Scénario de Marie : tout va bien (US-03 CA3) ----------

    @Test
    @DisplayName("US-03 CA3 : une annonce propre au prix normal est acceptée")
    void annoncePropre_estAcceptee() {
        Decision decision = analyseur.analyser("Carte Pikachu 1999", "Carte holographique, très bon état", PRIX_NORMAL);

        assertThat(decision.verdict()).isEqualTo(Verdict.ACCEPTE);
        // Pas de motif quand tout va bien.
        assertThat(decision.motif()).isNull();
    }

    // ---------- Scénario de Paul : coordonnées interdites (US-03 CA1 et CA2) ----------

    @ParameterizedTest(name = "email détecté : {0}")
    @ValueSource(strings = {
            "jean.dupont@mail.fr",
            "contact : JEAN_DUPONT+vente@gmail.com",
            "écrivez à jd@collector.shop pour négocier"
    })
    @DisplayName("US-03 CA1 : un email dans la description fait rejeter l'annonce")
    void email_estRejete(String description) {
        Decision decision = analyseur.analyser("Vinyle rare", "Très bon état. " + description, PRIX_NORMAL);

        assertThat(decision.verdict()).isEqualTo(Verdict.REJETE);
        assertThat(decision.motif()).isEqualTo(Decision.MOTIF_COORDONNEES);
    }

    @ParameterizedTest(name = "téléphone détecté : {0}")
    @ValueSource(strings = {
            "06 12 34 56 78",
            "0612345678",
            "06.12.34.56.78",
            "06-12-34-56-78",
            "+33612345678",
            "+33 6 12 34 56 78"
    })
    @DisplayName("US-03 CA2 : un téléphone, quel que soit son format, fait rejeter l'annonce")
    void telephone_estRejete(String telephone) {
        Decision decision = analyseur.analyser("Vinyle rare", "Appelez-moi au " + telephone + " le soir", PRIX_NORMAL);

        assertThat(decision.verdict()).isEqualTo(Verdict.REJETE);
    }

    @Test
    @DisplayName("Un téléphone caché dans le TITRE est aussi rejeté")
    void telephoneDansLeTitre_estRejete() {
        Decision decision = analyseur.analyser("Vinyle 0612345678", "Très bon état, pochette d'origine", PRIX_NORMAL);

        assertThat(decision.verdict()).isEqualTo(Verdict.REJETE);
    }

    // ---------- Les pièges : des nombres qui ne sont PAS des téléphones ----------

    @ParameterizedTest(name = "pas un téléphone : {0}")
    @ValueSource(strings = {
            "Lot de 2 500 cartes",
            "Édition 1999, numérotée 125/500",
            "Dimensions 30 x 40 cm, 3 kg",
            "Série de 10 20 30 40 50 figurines"
    })
    @DisplayName("Faux positifs : des nombres ordinaires ne font pas rejeter l'annonce")
    void nombresOrdinaires_sontAcceptes(String description) {
        Decision decision = analyseur.analyser("Objet de collection", description, PRIX_NORMAL);

        assertThat(decision.verdict()).isEqualTo(Verdict.ACCEPTE);
    }

    // ---------- Scénario de Julie : prix aberrant (US-05) ----------

    @Test
    @DisplayName("US-05 CA1 : un prix au-dessus de 50 000 € est signalé")
    void prixAberrant_estSignale() {
        Decision decision = analyseur.analyser("Montre de collection", "Montre suisse de 1960, boîte d'origine",
                new BigDecimal("75000"));

        assertThat(decision.verdict()).isEqualTo(Verdict.SIGNALE);
        assertThat(decision.motif()).isEqualTo(Decision.MOTIF_PRIX);
    }

    @Test
    @DisplayName("US-05 CA2 : un prix de 49,99 € n'est pas signalé")
    void petitPrix_nEstPasSignale() {
        Decision decision = analyseur.analyser("Montre de collection", "Montre suisse de 1960, boîte d'origine",
                new BigDecimal("49.99"));

        assertThat(decision.verdict()).isEqualTo(Verdict.ACCEPTE);
    }

    @Test
    @DisplayName("Valeur limite : 50 000 € pile n'est pas signalé (règle « plus de 50 000 € »)")
    void prixEgalAuSeuil_nEstPasSignale() {
        Decision decision = analyseur.analyser("Montre de collection", "Montre suisse de 1960, boîte d'origine",
                new BigDecimal("50000.00"));

        assertThat(decision.verdict()).isEqualTo(Verdict.ACCEPTE);
    }

    // ---------- Priorité des règles ----------

    @Test
    @DisplayName("Priorité : email + prix aberrant donne REJETE (la règle la plus grave gagne)")
    void emailEtPrixAberrant_estRejete() {
        Decision decision = analyseur.analyser("Montre de collection", "Contact : julie@mail.fr",
                new BigDecimal("75000"));

        assertThat(decision.verdict()).isEqualTo(Verdict.REJETE);
    }
}