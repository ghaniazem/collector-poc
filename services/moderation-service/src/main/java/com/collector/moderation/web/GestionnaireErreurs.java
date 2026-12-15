package com.collector.moderation.web;

import org.springframework.http.HttpStatus;
// ProblemDetail : objet Spring qui représente une erreur au format standard RFC 9457 (le même qu'article-service).
import org.springframework.http.ProblemDetail;
// Exception levée quand le JSON est illisible (virgule oubliée, "prix": "abc"...).
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
// Exception levée quand @Valid trouve des erreurs.
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
// @RestControllerAdvice : "service réclamations" commun à tous les contrôleurs, qui attrape leurs exceptions.
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.TreeMap;

/**
 * Transforme les exceptions en réponses HTTP propres, au format ProblemDetail.
 * Copie volontaire de celui d'article-service : les deux services répondent leurs erreurs de la même façon.
 */
@RestControllerAdvice
public class GestionnaireErreurs {

    /**
     * Données invalides (@Valid a échoué) -> 400 avec la liste des champs en erreur.
     * Exemple : "erreurs": { "prix": "le prix doit être supérieur à 0" }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail donneesInvalides(MethodArgumentNotValidException exception) {
        // TreeMap : dictionnaire "champ -> message", trié par ordre alphabétique (réponse stable).
        Map<String, String> erreurs = new TreeMap<>();
        for (FieldError erreur : exception.getBindingResult().getFieldErrors()) {
            // merge : si le champ a déjà un message, on met les deux bout à bout.
            erreurs.merge(erreur.getField(), erreur.getDefaultMessage(), (ancien, nouveau) -> ancien + " ; " + nouveau);
        }
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Un ou plusieurs champs sont invalides");
        probleme.setTitle("Données invalides");
        // setProperty : ajoute un champ libre "erreurs" dans le JSON de la réponse.
        probleme.setProperty("erreurs", erreurs);
        return probleme;
    }

    /**
     * JSON illisible -> 400 avec un message neutre (on ne dévoile pas le message technique de Jackson).
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail jsonIllisible(HttpMessageNotReadableException exception) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Le corps de la requête n'est pas un JSON valide ou contient un type incorrect");
        probleme.setTitle("Requête illisible");
        return probleme;
    }
}