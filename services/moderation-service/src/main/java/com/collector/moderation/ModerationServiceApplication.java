package com.collector.moderation;   // le "dossier" Java de la classe ; tous nos packages seront en dessous

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication = 3 annotations en une :
//  - @Configuration : cette classe peut déclarer des réglages Spring
//  - @EnableAutoConfiguration : Spring regarde les dépendances du pom (Web, Validation, Actuator) et configure tout seul Tomcat, Jackson (JSON), etc.
//  - @ComponentScan : Spring cherche les classes annotées (@Service, @RestController…) dans ce package et ses sous-packages
@SpringBootApplication
public class ModerationServiceApplication {

	// Point de départ du programme : lance Spring, qui démarre Tomcat sur le port 8081
	public static void main(String[] args) {
		SpringApplication.run(ModerationServiceApplication.class, args);
	}
}