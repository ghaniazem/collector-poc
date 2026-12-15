package com.collector.moderation;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
// @SpringBootTest : démarre toute l'application dans le test.
// contextLoads() est vide : si l'application démarre sans erreur, le test est vert.
// C'est un "test de fumée" : il ne prouve pas que les règles sont justes, seulement que tout se monte.
@SpringBootTest
class ModerationServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
