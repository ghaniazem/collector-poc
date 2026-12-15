package com.collector.moderation.web;

import com.collector.moderation.dto.VerificationRequest;
import com.collector.moderation.dto.VerificationResponse;
import com.collector.moderation.regles.AnalyseurAnnonce;
import com.collector.moderation.regles.Decision;
// @Valid : "déclenche la validation des annotations du DTO avant d'entrer dans la méthode".
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Le "guichet" de l'inspecteur : reçoit une annonce en JSON, renvoie un verdict en JSON.
 *
 * @RestController : cette classe répond à des requêtes HTTP, et ce que renvoient ses méthodes
 *                   est transformé automatiquement en JSON (par Jackson).
 * @RequestMapping("/verifications") : toutes les adresses de cette classe commencent par /verifications.
 *
 * Pas de couche "service" ici : il n'y a ni base de données, ni transaction, ni plusieurs étapes à orchestrer.
 * Le contrôleur appelle directement l'analyseur. Ajouter une classe qui ne ferait que "passer le plat" serait inutile
 * (principe YAGNI : "You Aren't Gonna Need It", on n'ajoute pas ce dont on n'a pas besoin).
 */
@RestController
@RequestMapping("/verifications")
public class VerificationController {

    // "final" : l'analyseur est donné une fois pour toutes, à la construction.
    private final AnalyseurAnnonce analyseur;

    /**
     * Injection par constructeur : Spring voit qu'il faut un AnalyseurAnnonce (@Component du morceau 2)
     * et le passe ici automatiquement.
     */
    public VerificationController(AnalyseurAnnonce analyseur) {
        this.analyseur = analyseur;
    }

    /**
     * POST /verifications : analyse une annonce.
     *
     * @PostMapping : cette méthode répond aux requêtes POST sur /verifications.
     * @RequestBody : "prends le JSON du corps de la requête et transforme-le en VerificationRequest".
     * @Valid : si une règle (@NotBlank, @Size...) n'est pas respectée, Spring lève MethodArgumentNotValidException
     *          AVANT d'entrer dans la méthode ; GestionnaireErreurs la transforme en 400.
     *
     * Réponse : 200 OK (et non 201 Created, car on ne crée rien : on donne juste un avis).
     */
    @PostMapping
    public VerificationResponse verifier(@Valid @RequestBody VerificationRequest requete) {
        Decision decision = analyseur.analyser(requete.titre(), requete.description(), requete.prix());
        return VerificationResponse.depuis(decision);
    }
}