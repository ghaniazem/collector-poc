package com.collector.moderation.web;

import com.collector.moderation.regles.AnalyseurAnnonce;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
// Injection d'un objet préparé par Spring dans le test.
import org.springframework.beans.factory.annotation.Autowired;
// @WebMvcTest : ne démarre QUE la couche web (contrôleurs + GestionnaireErreurs), pas toute l'application.
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
// @Import : ajoute une classe précise au mini-contexte de test.
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
// MockMvc : un faux navigateur qui envoie des requêtes au contrôleur, sans vrai serveur ni vrai port.
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test du CONTRAT d'API : on envoie du vrai JSON, on vérifie le code HTTP et le JSON reçu.
 *
 * @WebMvcTest(VerificationController.class) : mini-application avec seulement ce contrôleur.
 * @Import(AnalyseurAnnonce.class) : on garde le VRAI analyseur (et pas un faux Mockito), car on veut vérifier
 *   que le guichet + les règles donnent la bonne réponse de bout en bout. Le seuil est lu dans application.properties.
 */
@WebMvcTest(VerificationController.class)
@Import(AnalyseurAnnonce.class)
class VerificationControllerTest {

    // @Autowired : Spring nous donne le MockMvc qu'il a préparé.
    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Marie : annonce propre -> 200 ACCEPTE sans motif")
    void marie_estAcceptee() throws Exception {
        // Text block (Java 15+) : du texte sur plusieurs lignes entre """ ... """, pratique pour écrire du JSON.
        String json = """
                {"titre": "Carte Pikachu 1999", "description": "Carte holographique, tres bon etat", "prix": 120.00}
                """;

        mockMvc.perform(post("/verifications")
                        // On prévient que le corps est du JSON (sinon 415 Unsupported Media Type).
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                // 200 OK
                .andExpect(status().isOk())
                // jsonPath("$.verdict") : "le champ verdict à la racine du JSON".
                .andExpect(jsonPath("$.verdict").value("ACCEPTE"))
                // doesNotExist : motif null n'apparaît pas (ou vaut null) dans la réponse.
                .andExpect(jsonPath("$.motif").doesNotExist());
    }

    @Test
    @DisplayName("Paul : téléphone dans la description -> 200 REJETE « coordonnées interdites »")
    void paul_estRejete() throws Exception {
        String json = """
                {"titre": "Vinyle rare", "description": "Appelez-moi au 06 12 34 56 78", "prix": 80}
                """;

        mockMvc.perform(post("/verifications").contentType(MediaType.APPLICATION_JSON).content(json))
                // 200 et pas 400 : la DEMANDE est valide, c'est l'ANNONCE qui est refusée. Ce n'est pas une erreur technique.
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verdict").value("REJETE"))
                .andExpect(jsonPath("$.motif").value("coordonnées interdites"));
    }

    @Test
    @DisplayName("Julie : prix aberrant -> 200 SIGNALE « prix à vérifier »")
    void julie_estSignalee() throws Exception {
        String json = """
                {"titre": "Montre de collection", "description": "Montre suisse de 1960", "prix": 75000}
                """;

        mockMvc.perform(post("/verifications").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verdict").value("SIGNALE"))
                .andExpect(jsonPath("$.motif").value("prix à vérifier"));
    }

    @Test
    @DisplayName("Demande invalide (titre vide, prix négatif) -> 400 avec le détail par champ")
    void demandeInvalide_donne400() throws Exception {
        String json = """
                {"titre": "", "description": "Description assez longue", "prix": -5}
                """;

        mockMvc.perform(post("/verifications").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Données invalides"))
                // On vérifie seulement que les deux champs fautifs sont cités (le texte exact peut contenir 2 messages).
                .andExpect(jsonPath("$.erreurs.titre").exists())
                .andExpect(jsonPath("$.erreurs.prix").value("le prix doit être supérieur à 0"));
    }

    @Test
    @DisplayName("JSON cassé -> 400 « Requête illisible »")
    void jsonCasse_donne400() throws Exception {
        mockMvc.perform(post("/verifications").contentType(MediaType.APPLICATION_JSON).content("{\"titre\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requête illisible"));
    }
}