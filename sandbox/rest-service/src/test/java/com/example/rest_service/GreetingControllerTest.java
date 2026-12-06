package com.example.rest_service;

// Outils de JUnit 5, le framework de test Java (déjà inclus par Spring Boot).
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires du GreetingController.
 *
 * Un test unitaire vérifie UNE petite partie du code, isolée du reste :
 * ici, on appelle directement la méthode Java greeting(...),
 * sans démarrer le serveur web ni passer par le navigateur.
 *
 * Chaque test suit le même schéma en 3 temps (Arrange / Act / Assert) :
 *  1. Préparer  : créer ce dont on a besoin
 *  2. Agir      : appeler la méthode à tester
 *  3. Vérifier  : comparer le résultat obtenu au résultat attendu
 */
class GreetingControllerTest {

    /**
     * @Test indique à JUnit que cette méthode est un test à exécuter.
     * Le nom de la méthode décrit le comportement attendu.
     */
    @Test
    void ditBonjourAuNomDonne() {
        // 1. Préparer : on crée le contrôleur nous-mêmes, comme un objet Java ordinaire.
        GreetingController controller = new GreetingController();

        // 2. Agir : on appelle la méthode comme si l'URL était /greeting?name=Ghania
        Greeting resultat = controller.greeting("Ghania");

        // 3. Vérifier : assertEquals(valeurAttendue, valeurObtenue)
        //    Si les deux valeurs sont différentes, le test échoue.
        assertEquals("Hello, Ghania!", resultat.content());
        assertEquals(1, resultat.id()); // premier appel, donc id = 1
    }

    @Test
    void lIdAugmenteAChaqueAppel() {
        // 1. Préparer
        GreetingController controller = new GreetingController();

        // 2. Agir : deux appels successifs
        Greeting premier = controller.greeting("A");
        Greeting deuxieme = controller.greeting("B");

        // 3. Vérifier : le compteur est bien passé de 1 à 2
        assertEquals(1, premier.id());
        assertEquals(2, deuxieme.id());
    }
}