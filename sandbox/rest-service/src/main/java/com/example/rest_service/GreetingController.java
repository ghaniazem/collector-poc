package com.example.rest_service;

import java.util.concurrent.atomic.AtomicLong;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST : reçoit les requêtes HTTP et renvoie les réponses.
 *
 * @RestController indique à Spring deux choses :
 *  1. Cette classe est un "composant" : Spring en crée UNE seule instance au démarrage
 *     (on parle de "bean"). Cette même instance traite toutes les requêtes.
 *  2. Ce que renvoient ses méthodes est écrit directement dans la réponse HTTP,
 *     converti en JSON, et non pas utilisé comme nom de page HTML.
 */
@RestController
public class GreetingController {

    /**
     * Modèle du message. "%s" sera remplacé par le nom.
     * static : la constante appartient à la classe, pas à une instance.
     * final  : sa valeur ne peut pas changer.
     * Par convention, les constantes s'écrivent en MAJUSCULES.
     */
    private static final String TEMPLATE = "Hello, %s!";

    /**
     * Compteur qui donne un numéro unique à chaque réponse.
     *
     * Pourquoi AtomicLong et pas un simple "long" ?
     * Le serveur traite plusieurs requêtes EN MÊME TEMPS (une par thread),
     * et elles partagent toutes ce même contrôleur. Avec un "long" classique,
     * deux requêtes simultanées pourraient lire la même valeur et obtenir le même id.
     * AtomicLong garantit que chaque incrément est indivisible ("atomique"),
     * donc chaque requête reçoit un numéro différent. On dit que c'est "thread-safe".
     */
    private final AtomicLong counter = new AtomicLong();

    /**
     * Répond aux requêtes HTTP GET sur l'URL /greeting.
     *
     * @GetMapping("/greeting") : associe la méthode HTTP GET + le chemin /greeting
     * à cette méthode Java. (On aura aussi @PostMapping pour créer, @PutMapping
     * pour modifier, @DeleteMapping pour supprimer.)
     *
     * @RequestParam : lit un paramètre dans l'URL, après le "?".
     *  - http://localhost:8080/greeting?name=Ghania  -> name = "Ghania"
     *  - http://localhost:8080/greeting              -> name = "World" (valeur par défaut)
     *
     * @param name le nom à saluer
     * @return un objet Greeting, que Spring convertit en JSON
     */
    @GetMapping("/greeting")
    public Greeting greeting(@RequestParam(defaultValue = "World") String name) {
        // incrementAndGet() ajoute 1 au compteur puis renvoie la nouvelle valeur.
        long id = counter.incrementAndGet();

        // formatted(name) remplace %s par le nom : "Hello, Ghania!"
        String message = TEMPLATE.formatted(name);

        // On construit la réponse. Spring la transforme en JSON pour le navigateur.
        return new Greeting(id, message);
    }
}