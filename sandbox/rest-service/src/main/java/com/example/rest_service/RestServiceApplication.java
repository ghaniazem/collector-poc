// Le "package" indique dans quel dossier logique se trouve la classe.
// Il doit correspondre à l'arborescence : src/main/java/com/example/rest_service
package com.example.rest_service;

// On importe les classes de Spring Boot dont on a besoin.
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de l'application : c'est la classe qu'on lance.
 *
 * L'annotation @SpringBootApplication regroupe 3 comportements :
 *  1. @Configuration : cette classe peut déclarer des réglages pour Spring.
 *  2. @EnableAutoConfiguration : Spring configure tout seul ce dont on a besoin
 *     d'après les dépendances du pom.xml. Ici, comme on a "Spring Web",
 *     il démarre automatiquement un serveur web Tomcat sur le port 8080.
 *  3. @ComponentScan : Spring parcourt ce package et ses sous-packages pour
 *     trouver nos classes annotées (@RestController, @Service...) et les créer.
 *     C'est pour ça que GreetingController doit être dans le même package.
 */
@SpringBootApplication
public class RestServiceApplication {

	/**
	 * Méthode main : le programme Java commence ici.
	 * SpringApplication.run(...) démarre Spring, crée les objets nécessaires
	 * (dont notre contrôleur) et lance le serveur web.
	 *
	 * @param args arguments de la ligne de commande (on ne les utilise pas)
	 */
	public static void main(String[] args) {
		SpringApplication.run(RestServiceApplication.class, args);
	}
}