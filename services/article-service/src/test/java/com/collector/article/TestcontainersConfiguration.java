package com.collector.article;

// (imports générés : TestConfiguration, Bean, ServiceConnection, PostgreSQLContainer, DockerImageName)

/**
 * Configuration de test partagée : fournit un PostgreSQL jetable (Testcontainers) aux tests qui l'importent.
 */
// @TestConfiguration : configuration Spring utilisée seulement dans les tests.
// proxyBeanMethods = false : petite optimisation, Spring n'a pas besoin d'intercepter les appels de méthodes.
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

	// @Bean : Spring gère cet objet (il démarre le conteneur avant les tests et l'arrête après).
	// @ServiceConnection : Spring lit tout seul l'URL, l'utilisateur et le mot de passe du conteneur
	// et s'y connecte, à la place de ceux d'application.properties. Plus besoin de DB_PASSWORD dans les tests.
	@Bean
	@ServiceConnection
	public PostgreSQLContainer postgresContainer() {
		// Image PostgreSQL 16, la même version que compose.yaml.
		return new PostgreSQLContainer(DockerImageName.parse("postgres:16"));
	}
}
