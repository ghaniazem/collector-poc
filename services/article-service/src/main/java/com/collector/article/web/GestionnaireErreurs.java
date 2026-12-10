package com.collector.article.web;

import com.collector.article.service.ArticleIntrouvableException;
import org.springframework.http.HttpStatus;
// ProblemDetail : objet Spring qui représente une erreur au format standard RFC 9457.
import org.springframework.http.ProblemDetail;
// Exception levée quand le JSON est illisible (virgule oubliée, "prix": "abc"...).
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
// Exception levée quand @Valid trouve des erreurs.
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
// @RestControllerAdvice : "guichet" commun à tous les contrôleurs, qui attrape leurs exceptions.
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.TreeMap;

/**
 * Le "service réclamations" : transforme les exceptions en réponses HTTP propres, au format ProblemDetail.
 * Un seul endroit pour toutes les erreurs = des réponses cohérentes, et aucune trace technique qui fuit.
 */
@RestControllerAdvice
public class GestionnaireErreurs {

    /**
     * Article introuvable -> 404 (backlog US-06 CA2 et CA3).
     * @ExceptionHandler(X.class) : "quand une exception X sort d'un contrôleur, appelle cette méthode".
     * Spring lit le statut dans le ProblemDetail renvoyé et l'utilise comme code HTTP.
     */
    @ExceptionHandler(ArticleIntrouvableException.class)
    public ProblemDetail articleIntrouvable(ArticleIntrouvableException exception) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        probleme.setTitle("Article introuvable");
        return probleme;
    }

    /**
     * Données invalides (@Valid a échoué) -> 400 avec la liste des champs en erreur (backlog US-01 CA2 et CA3).
     * Exemple de réponse : "erreurs": { "prix": "le prix doit être supérieur à 0" }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail donneesInvalides(MethodArgumentNotValidException exception) {
        // TreeMap : un dictionnaire "champ -> message", trié par ordre alphabétique (réponse stable, pratique pour les tests).
        Map<String, String> erreurs = new TreeMap<>();

        // On parcourt chaque erreur de champ trouvée par la validation.
        for (FieldError erreur : exception.getBindingResult().getFieldErrors()) {
            // merge : si le champ a déjà un message (ex. titre vide = @NotBlank ET @Size), on les met bout à bout.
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
     * JSON illisible -> 400, avec un message neutre.
     * On ne renvoie PAS le message technique de Jackson (il dévoile des noms de classes Java).
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail jsonIllisible(HttpMessageNotReadableException exception) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Le corps de la requête n'est pas un JSON valide ou contient un type incorrect");
        probleme.setTitle("Requête illisible");
        return probleme;
    }
}