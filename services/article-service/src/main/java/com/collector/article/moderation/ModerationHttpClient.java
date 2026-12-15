package com.collector.article.moderation;

// Logger : pour écrire un message dans les logs (et plus tard dans Log Analytics sur Azure).
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
// @Value : lit une valeur dans application.properties.
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
// @Component : Spring crée un objet de cette classe et le branche partout où on demande un ModerationClient.
import org.springframework.stereotype.Component;
// RestClient : le "téléphone" de Spring pour appeler une autre API en HTTP.
import org.springframework.web.client.RestClient;
// RestClientException : la famille de toutes les erreurs possibles d'un appel (injoignable, délai dépassé, 500, JSON illisible...).
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;

/**
 * Le VRAI appareil branché sur la prise ModerationClient : il téléphone à moderation-service.
 * Il remplace ModerationProvisoire (qui acceptait tout). ArticleService, lui, ne change pas d'une ligne.
 */
@Component
public class ModerationHttpClient implements ModerationClient {

    // Le motif utilisé quand l'inspecteur ne répond pas (fail closed).
    public static final String MOTIF_INDISPONIBLE = "modération indisponible";

    // Un logger par classe : les messages seront préfixés par le nom de la classe.
    private static final Logger LOG = LoggerFactory.getLogger(ModerationHttpClient.class);

    // Le téléphone, réglé une fois pour toutes sur l'adresse de moderation-service.
    private final RestClient restClient;

    /**
     * Injection par constructeur.
     *
     * @param builder un "kit de fabrication" de RestClient fourni par Spring Boot (starter restclient).
     *                Il contient déjà les délais d'attente réglés dans application.properties
     *                (spring.http.clients.connect-timeout et read-timeout).
     * @param urlModeration l'adresse de moderation-service, lue dans "moderation.url".
     *                      En local : http://localhost:8081 ; sur Azure : une autre adresse, sans recompiler.
     */
    public ModerationHttpClient(RestClient.Builder builder,
                                @Value("${moderation.url}") String urlModeration) {
        // baseUrl : toutes les requêtes partiront de cette adresse. build() : on fabrique le téléphone.
        this.restClient = builder.baseUrl(urlModeration).build();
    }

    /**
     * Demande l'avis de moderation-service.
     * Si quoi que ce soit se passe mal, on ne publie PAS : l'annonce est signalée (elle reste EN_ATTENTE).
     */
    @Override
    public DecisionModeration verifier(String titre, String description, BigDecimal prix) {
        try {
            DecisionModeration decision = restClient
                    // POST http://localhost:8081/verifications
                    .post()
                    .uri("/verifications")
                    // On annonce un corps JSON (sinon moderation-service répondrait 415).
                    .contentType(MediaType.APPLICATION_JSON)
                    // Le formulaire, transformé automatiquement en JSON par Jackson.
                    .body(new DemandeVerification(titre, description, prix))
                    // retrieve() : on envoie et on récupère la réponse. Une réponse 4xx ou 5xx lève une RestClientException.
                    .retrieve()
                    // On transforme le JSON {"verdict": "...", "motif": "..."} en DecisionModeration.
                    // Ça marche parce que les noms des champs ET des valeurs (ACCEPTE, REJETE, SIGNALE) sont identiques des deux côtés.
                    .body(DecisionModeration.class);

            // Réponse vide ou sans verdict : on ne sait pas, donc on ne publie pas.
            if (decision == null || decision.verdict() == null) {
                LOG.warn("Reponse de moderation-service vide ou sans verdict : annonce mise en attente");
                return indisponible();
            }
            return decision;

        } catch (RestClientException exception) {
            // Service arrêté, délai dépassé, erreur 500, verdict inconnu... : FAIL CLOSED.
            // On note la cause dans les logs (sans le contenu de l'annonce : pas de données personnelles dans les logs).
            LOG.warn("moderation-service injoignable ou en erreur ({}) : annonce mise en attente",
                    exception.getClass().getSimpleName());
            return indisponible();
        }
    }

    /** La décision de repli : SIGNALE => l'article reste EN_ATTENTE, un humain vérifiera. */
    private static DecisionModeration indisponible() {
        return new DecisionModeration(Verdict.SIGNALE, MOTIF_INDISPONIBLE);
    }
}