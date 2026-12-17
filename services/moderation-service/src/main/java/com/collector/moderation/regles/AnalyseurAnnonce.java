package com.collector.moderation.regles;

// @Value : lit une valeur dans application.properties (ici moderation.prix-max).
import org.springframework.beans.factory.annotation.Value;
// @Component : Spring crée UN objet de cette classe au démarrage, réutilisable partout (morceau 3).
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;
// Pattern : une expression régulière "compilée", c'est-à-dire préparée une fois pour être utilisée très vite ensuite.
import java.util.regex.Pattern;

/**
 * L'inspecteur : il lit une annonce et rend une Decision.
 * Classe "pure" : pas de HTTP, pas de base. On peut donc la tester avec un simple "new", sans démarrer Spring.
 */
@Component
public class AnalyseurAnnonce {

    /*
     * Gabarit d'un EMAIL : "quelque chose @ quelque chose . au moins 2 lettres".
     *   [A-Za-z0-9._%+-]+   une ou plusieurs lettres, chiffres ou . _ % + -   (la partie avant @ : jean.dupont)
     *   @                   l'arobase
     *   [A-Za-z0-9.-]+      le nom de domaine                                  (mail)
     *   \\.                 un point (\\. en Java = "un vrai point", car . tout seul veut dire "n'importe quel caractère")
     *   [A-Za-z]{2,}        l'extension, au moins 2 lettres                    (fr, com, shop)
     * "static final" : le gabarit est préparé UNE fois pour toute l'application, pas à chaque annonce.
     */
    private static final Pattern EMAIL =
            Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    /*
     * Gabarit d'un TÉLÉPHONE français : 06 12 34 56 78, 0612345678, 06.12.34.56.78, 06-12-34-56-78,
     * +33612345678, +33 6 12 34 56 78, 0033612345678.
     *   (?<!\\d)                 juste avant : PAS de chiffre (on ne veut pas attraper la fin d'un nombre plus long)
     *   (?:\\+33\\s?|0033\\s?|0)  le début : +33 (espace possible), 0033 ou 0.  (?: ) = un groupe "juste pour regrouper"
     *   [1-9]                    un chiffre de 1 à 9 (le 6 de 06, le 1 de 01...)
     *   (?:[\\s.-]?\\d{2}){4}     4 fois : un séparateur facultatif (espace, point ou tiret) puis 2 chiffres
     *   (?!\\d)                  juste après : PAS de chiffre
     * Exemple qui NE correspond PAS : "Lot de 2 500 cartes" (ne commence ni par 0 ni par +33).
     */
    private static final Pattern TELEPHONE =
            Pattern.compile("(?<!\\d)(?:\\+33\\s?|0033\\s?|0)[1-9](?:[\\s.-]?\\d{2}){4}(?!\\d)");

    // Seuil au-dessus duquel un prix est aberrant. "final" : fixé une fois, à la construction.
    private final BigDecimal prixMax;

    /**
     * Injection par constructeur : Spring lit "moderation.prix-max" dans application.properties
     * et convertit tout seul le texte "50000" en BigDecimal.
     * Dans les tests, on appellera simplement : new AnalyseurAnnonce(new BigDecimal("50000")).
     */
    public AnalyseurAnnonce(@Value("${moderation.prix-max}") BigDecimal prixMax) {
        this.prixMax = prixMax;
    }

    /**
     * Analyse une annonce. L'ordre des règles compte :
     * 1) coordonnées (REJETE) d'abord, car c'est la règle la plus grave ;
     * 2) prix ensuite (SIGNALE) ;
     * 3) sinon ACCEPTE.
     */
    public Decision analyser(String titre, String description, BigDecimal prix) {
        // On contrôle le titre ET la description, réunis en un seul texte.
        // Objects.toString(x, "") : si x vaut null, on prend "" (évite un plantage NullPointerException).
        String texte = Objects.toString(titre, "") + " " + Objects.toString(description, "");

        // find() : "le gabarit apparaît-il QUELQUE PART dans le texte ?" (et non "le texte entier est-il un email ?").
        if (EMAIL.matcher(texte).find() || TELEPHONE.matcher(texte).find()) {
            return Decision.rejeteeCoordonnees();
        }

        // compareTo : la bonne façon de comparer deux BigDecimal. Résultat > 0 = "prix est plus grand que prixMax".
        // "plus de 50 000 €" (backlog US-05 CA1) : donc 50 000 pile n'est PAS signalé.
        if (prix != null && prix.compareTo(prixMax) >= 0) {
            return Decision.signaleePrix();
        }

        return Decision.acceptee();
    }
}