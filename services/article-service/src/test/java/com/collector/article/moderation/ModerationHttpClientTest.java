package com.collector.article.moderation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
// @RestClientTest : ne démarre QUE ce qu'il faut pour tester un client HTTP (RestClient.Builder, Jackson),
// et branche un faux serveur (MockRestServiceServer) à la place du vrai réseau.
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
// MockRestServiceServer : un "faux moderation-service". On lui dit à l'avance ce qu'il doit recevoir et répondre.
import org.springframework.test.web.client.MockRestServiceServer;

import java.math.BigDecimal;
import java.net.SocketTimeoutException;

import static org.assertj.core.api.Assertions.assertThat;
// Ce que le faux serveur doit RECEVOIR (vérifications sur la requête envoyée par article-service).
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
// Ce que le faux serveur doit RÉPONDRE.
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Tests du "téléphone" vers moderation-service, SANS lancer moderation-service.
 *
 * @RestClientTest(ModerationHttpClient.class) : mini-contexte avec seulement notre client.
 * properties = ... : on fixe l'adresse de moderation-service pour le test (une adresse imaginaire suffit,
 *   le faux serveur intercepte tout avant le réseau).
 */
@RestClientTest(value = ModerationHttpClient.class, properties = "moderation.url=http://moderation.test")
class ModerationHttpClientTest {

    private static final String URL = "http://moderation.test/verifications";

    // Le client à tester (le vrai, créé par Spring).
    @Autowired
    private ModerationHttpClient client;

    // Le faux moderation-service, préparé par @RestClientTest.
    @Autowired
    private MockRestServiceServer serveur;

    @Test
    @DisplayName("Contrat : envoie POST /verifications avec titre, description, prix en JSON et lit ACCEPTE")
    void envoieLeBonFormulaire_etLitAccepte() {
        // GIVEN : le faux serveur attend une requête précise...
        serveur.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                // jsonPath : on vérifie chaque champ du JSON ENVOYÉ (c'est la partie "entrée" du contrat).
                .andExpect(jsonPath("$.titre").value("Carte Pikachu 1999"))
                .andExpect(jsonPath("$.description").value("Carte holographique, tres bon etat"))
                .andExpect(jsonPath("$.prix").value(120.00))
                // ...et répond comme le ferait moderation-service.
                .andRespond(withSuccess("{\"verdict\":\"ACCEPTE\",\"motif\":null}", MediaType.APPLICATION_JSON));

        // WHEN : article-service téléphone.
        DecisionModeration decision = client.verifier("Carte Pikachu 1999",
                "Carte holographique, tres bon etat", new BigDecimal("120.00"));

        // THEN : la réponse est bien comprise...
        assertThat(decision.verdict()).isEqualTo(Verdict.ACCEPTE);
        assertThat(decision.motif()).isNull();
        // ...et le faux serveur a bien reçu TOUT ce qu'il attendait (sinon le test échoue ici).
        serveur.verify();
    }

    @Test
    @DisplayName("Contrat : lit REJETE et son motif (Paul)")
    void litRejeteEtMotif() {
        serveur.expect(requestTo(URL))
                .andRespond(withSuccess("{\"verdict\":\"REJETE\",\"motif\":\"coordonnées interdites\"}",
                        MediaType.APPLICATION_JSON));

        DecisionModeration decision = client.verifier("Vinyle rare", "Appelez-moi au 06 12 34 56 78",
                new BigDecimal("80"));

        assertThat(decision.verdict()).isEqualTo(Verdict.REJETE);
        assertThat(decision.motif()).isEqualTo("coordonnées interdites");
    }

    @Test
    @DisplayName("Fail closed : moderation-service répond 500 -> SIGNALE « modération indisponible »")
    void erreurServeur_donneSignale() {
        // withStatus(500) : le faux serveur simule une panne interne de moderation-service.
        serveur.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        DecisionModeration decision = client.verifier("Carte Pikachu 1999",
                "Carte holographique, tres bon etat", new BigDecimal("120"));

        assertThat(decision.verdict()).isEqualTo(Verdict.SIGNALE);
        assertThat(decision.motif()).isEqualTo(ModerationHttpClient.MOTIF_INDISPONIBLE);
    }

    @Test
    @DisplayName("Fail closed : délai dépassé (moderation-service trop lent) -> SIGNALE")
    void delaiDepasse_donneSignale() {
        // On simule un délai dépassé : au lieu de répondre, le faux serveur lève l'exception
        // que lèverait le vrai réseau après 3 s sans réponse (read-timeout).
        serveur.expect(requestTo(URL)).andRespond(requete -> {
            throw new SocketTimeoutException("Read timed out");
        });

        DecisionModeration decision = client.verifier("Carte Pikachu 1999",
                "Carte holographique, tres bon etat", new BigDecimal("120"));

        assertThat(decision.verdict()).isEqualTo(Verdict.SIGNALE);
        assertThat(decision.motif()).isEqualTo(ModerationHttpClient.MOTIF_INDISPONIBLE);
    }

    @Test
    @DisplayName("Fail closed : verdict inconnu (contrat cassé) -> SIGNALE, jamais publié")
    void verdictInconnu_donneSignale() {
        // Si un jour moderation-service renvoie une valeur que article-service ne connaît pas
        // (ex. après une mise à jour non coordonnée), on ne doit SURTOUT PAS publier.
        serveur.expect(requestTo(URL))
                .andRespond(withSuccess("{\"verdict\":\"BLOQUE\",\"motif\":\"nouvelle regle\"}",
                        MediaType.APPLICATION_JSON));

        DecisionModeration decision = client.verifier("Carte Pikachu 1999",
                "Carte holographique, tres bon etat", new BigDecimal("120"));

        assertThat(decision.verdict()).isEqualTo(Verdict.SIGNALE);
        assertThat(decision.motif()).isEqualTo(ModerationHttpClient.MOTIF_INDISPONIBLE);
    }
    @Test
    @DisplayName("Fail closed : réponse 200 SANS verdict -> SIGNALE, jamais publié")
    void reponseSansVerdict_donneSignale() {
        // Le faux serveur répond "200 OK" avec un JSON valide... mais sans le champ "verdict".
        // Côté Java, decision n'est pas null, mais decision.verdict() vaut null : 2e moitié du "||".
        serveur.expect(requestTo(URL))
                .andRespond(withSuccess("{\"motif\":\"oubli du verdict\"}", MediaType.APPLICATION_JSON));

        DecisionModeration decision = client.verifier("Carte Pikachu 1999",
                "Carte holographique, tres bon etat", new BigDecimal("120"));

        // On ne sait pas ce que moderation-service a décidé : donc on ne publie pas.
        assertThat(decision.verdict()).isEqualTo(Verdict.SIGNALE);
        assertThat(decision.motif()).isEqualTo(ModerationHttpClient.MOTIF_INDISPONIBLE);
    }

    @Test
    @DisplayName("Fail closed : réponse 200 avec un corps VIDE -> SIGNALE, jamais publié")
    void reponseVide_donneSignale() {
        // withSuccess() sans contenu : "200 OK" mais rien dedans.
        // Côté Java, decision vaut null : 1re moitié du "||".
        serveur.expect(requestTo(URL)).andRespond(withSuccess());

        DecisionModeration decision = client.verifier("Carte Pikachu 1999",
                "Carte holographique, tres bon etat", new BigDecimal("120"));

        assertThat(decision.verdict()).isEqualTo(Verdict.SIGNALE);
        assertThat(decision.motif()).isEqualTo(ModerationHttpClient.MOTIF_INDISPONIBLE);
    }
}