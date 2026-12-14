\# Journal de bord – POC Collector



\## Semaine 1 (2-6 déc. 2026) – Installation du poste



\### Environnement

\- Machine : ... (processeur, RAM) – Windows 11

\- WSL2 : Ubuntu 24.04.3 LTS, noyau 6.6.87.1-microsoft-standard-WSL2

\- Docker Desktop : déjà installé (version : `docker --version` → 28.1.1)

\- JDK : Eclipse Temurin 17.0.15 (déjà installé, conservé à la place du 21)

\- Git : 2.49.0

\- IDE : IntelliJ IDEA (version : 2025.1.2)

\- Dépôt : github.com/ghaniazem/collector-poc (public), cloné dans D:\\Bloc\\collector-poc

\- Cloud : Azure for Students activé le 03/12/2026 – 100 $ de crédit, expire le 03/12/2027

\- Qualité : SonarCloud, organisation « ghaniazem », projet collector-poc importé



\### Difficultés et solutions

\- Ubuntu déjà installé → `wsl --install` a renvoyé ERROR\_ALREADY\_EXISTS ; vérifié avec `wsl -l -v` (version 2).

\- Distribution par défaut = docker-desktop → corrigé avec `wsl --set-default Ubuntu`.

\- Mot de passe Ubuntu oublié → réinitialisé via `wsl -d Ubuntu -u root` puis `passwd`.

\- Inscription Azure : la page « compte gratuit » (200 $ sur 30 jours, demande TVA/SIRET) ne convenait pas → utilisé l'offre Azure for Students (12 mois, sans carte).

\- SonarCloud : la première analyse automatique échoue car le dépôt n'a pas encore de code (normal).

- IntelliJ : « Unable to create injector (Guice) » au chargement Maven, car le wrapper utilise Maven 3.10.2, non supporté par l'IDE → Maven home = Bundled dans IntelliJ, mvnw en ligne de commande.

- Package généré par start.spring.io = com.example.rest_service (tiret bas) → lignes package adaptées.

- Git « dubious ownership » : dépôt cloné depuis un terminal administrateur → `git config --global --add safe.directory D:/Bloc/collector-poc` ; ne plus ouvrir les terminaux en administrateur.

- Avertissements LF/CRLF au `git add` : sans conséquence (fins de ligne Windows/Linux).


### Décisions
- Plan A (Spring Boot) retenu, point d'étape le 20/12/2026.
- Java 17 (LTS) conservé plutôt que 21 : compatible Spring Boot, évite un conflit d'installation.
- Aucune ressource Azure avant février, pour préserver le crédit.

\### Temps passé

\- 4 h

\## Semaine 2 (6 déc. 2026) – Expérimentation EXP-02 : Spring Data JPA + PostgreSQL

\### Objectif et hypothèse

\- Objectif : valider la pile de persistance prévue pour article-service, dans le bac à sable, avant de l'utiliser dans services/.

\- Hypothèse : avec Spring Data JPA, on peut enregistrer et relire des articles dans PostgreSQL sans écrire de SQL, avec une base lancée par Docker Compose, et tester le repository automatiquement avec JUnit 5.

\### Environnement

\- Dossier : sandbox/articles-jpa (isolé de services/, aucune ressource cloud)
\- Spring Boot 4 (généré sur start.spring.io) – Java 17 – Maven wrapper
\- Dépendances : Spring Web (spring-boot-starter-webmvc), Spring Data JPA, PostgreSQL Driver ; tests : spring-boot-starter-data-jpa-test
\- Base : image postgres:16 (16.16) via compose.yaml, conteneur articles-db, base/utilisateur articles/collector, volume articles-data
\- Port : 5433 sur le poste → 5432 dans le conteneur

\###Critères de réussite (fixés avant l'expérimentation)

\- PostgreSQL démarre avec une seule commande (docker compose up -d).
\- L'application se connecte à la base (log HikariPool-1 - Start completed).
\- Hibernate crée la table article à partir de l'entité Java.
\- POST /articles crée un article, GET /articles le relit, et il est visible en SQL.
\- Au moins un test automatisé du repository passe au vert.

\### Réalisé

\- compose.yaml (PostgreSQL 16) + vérification SELECT version(); → PostgreSQL 16.16
\- application.properties : URL JDBC localhost:5433/articles, identifiants, ddl-auto=update, show-sql=true
\- Entité Article (id, titre, description, prix en BigDecimal), ArticleRepository (JpaRepository + requête dérivée findByTitreContainingIgnoreCase), ArticleController (GET et POST /articles)
\- ArticleRepositoryTest avec @DataJpaTest : 2 tests (enregistrement + recherche par mot-clé), rollback automatique après chaque test

\### Résultats

\- Critère 1 ✅ : docker compose ps → Up
\- Critère 2 ✅ : log HikariPool-1 - Start completed
\- Critère 3 ✅ : log Hibernate create table article (...)
\- Critère 4 ✅ : POST → article id 1 (« Carte Pikachu 1999 », 120.00) ; GET → même article ; SELECT * FROM article OK
\- Critère 5 ✅ : .\mvnw.cmd test → Tests run: 3, Failures: 0, Errors: 0 → BUILD SUCCESS
\- Hypothèse validée.

\### Difficultés et solutions

\- Conteneur bloqué au statut Created (docker exec → « is not running », logs vides) : le port 5432 était déjà pris sur le poste par un autre processus Docker/WSL (Bind for 0.0.0.0:5432 failed: port is already allocated, vérifié avec Get-NetTCPConnection -LocalPort 5432) → port hôte changé en 5433 ("5433:5432") et URL JDBC adaptée.
\- Projet décompressé dans articles-jpa\articles-jpa (Explorateur Windows) → contenu remonté d'un niveau avec Move-Item.
\- IntelliJ : Cannot resolve symbol 'jakarta' alors que le pom.xml était correct → dépendances Maven non chargées par l'IDE : Maven home = Bundled + « Reload All Maven Projects » ; contrôle avec .\mvnw.cmd compile.

\### Décisions

\- Spring Data JPA + PostgreSQL retenus pour article-service.
\- PostgreSQL local via Docker Compose pour le développement.
\- Points à corriger dans services/ (acceptables uniquement en bac à sable) :
	- ddl-auto=update → migrations versionnées avec Flyway ;
	- mot de passe en clair → variables d'environnement (puis secrets Azure) + Gitleaks dans le pipeline ;
	- tests dépendant de la base Docker Compose → Testcontainers (tests autonomes en CI) ;
	- entité exposée directement dans l'API → DTO + validation (@Valid) + couche service.
\- 4 indicateurs qualité ISO 25010 rédigés dans docs/qualite/indicateurs-iso25010.md : couverture ≥ 80 % (JaCoCo/SonarCloud), ratio de dette ≤ 5 % (SonarCloud), 0 vulnérabilité critique/haute et 0 secret (Trivy, SonarCloud, Gitleaks), temps de réponse moyen < 500 ms et disponibilité ≥ 99 % à 50 utilisateurs (Siege).

\### Temps passé
~3 h 


## Semaine 3 (7-13 déc. 2026) – Expérimentation EXP-03 : article-service

### Objectif et hypothèse
- Objectif : construire le premier vrai service du POC (`services/article-service`) en appliquant les décisions de l'EXP-02.
- Hypothèse : en séparant le code en couches (contrôleur / service / repository), avec DTO, validation, Flyway et Testcontainers, on obtient un service qui fonctionne, testé automatiquement (au moins 3 tests) et prêt pour la CI, avant le point d'étape du 20/12.

### Environnement
- Dossier : `services/article-service`
- Spring Boot 4.2.0 – Java 17 – Maven wrapper – package `com.collector.article`
- Dépendances : Spring Web, Spring Data JPA, PostgreSQL Driver, Flyway, Validation, Testcontainers, Actuator
- Base de dev : `compose.yaml`, image `postgres:16`, conteneur `article-service-db`, port hôte 5434 (5432 pris par un autre projet, 5433 par le bac à sable)
- Mot de passe : fichier `.env` (ignoré par Git) + variable d'environnement `DB_PASSWORD`

### Critères de réussite (fixés avant l'expérimentation)
1. Backlog du POC rédigé : user stories priorisées avec critères d'acceptation Given/When/Then.
2. La table est créée par un script Flyway versionné, et Hibernate la valide au démarrage.
3. Aucun secret dans le dépôt.
4. L'entité n'est jamais exposée par l'API (DTO en entrée et en sortie).
5. Les erreurs renvoient les bons codes HTTP : 400 (données invalides), 404 (article introuvable).
6. Au moins 3 tests automatisés verts : service (Mockito), repository (Testcontainers), contrôleur (MockMvc).

### Réalisé
- **Backlog** (`docs/backlog.md`, v1.1) : 8 user stories priorisées en MoSCoW, critères Given/When/Then, exigences non fonctionnelles reliées aux indicateurs ISO 25010, Definition of Done, table de traçabilité critère → test. Ajout d'une US-09 « page web de démonstration ».
- **Projet** généré sur start.spring.io ; test `contextLoads` vert avec un PostgreSQL Testcontainers.
- **Flyway** : script `V1__creation_table_article.sql` (contraintes NOT NULL, CHECK prix > 0, CHECK sur le statut, index sur le statut) ; `ddl-auto=validate`.
- **Modèle** : enum `StatutArticle` (EN_ATTENTE, PUBLIE, REJETE) ; entité `Article` sans setters, changements de statut par `publier()`, `rejeter(motif)`, `signaler(motif)`.
- **Repository** : `findByStatutOrderByDateCreationDesc`, `findByIdAndStatut`.
- **DTO** `ArticleRequest` / `ArticleResponse` : l'entité n'est plus exposée ; le client ne peut pas fixer l'id ni le statut (protection contre le *mass assignment*).
- **Validation** alignée sur le backlog (titre 3-100, description 10-2000, prix > 0, 2 décimales) et sur les contraintes SQL.
- **Couche service** `ArticleService` : création + contrôle, liste des publiés, détail → `ArticleIntrouvableException`.
- **Contrôleur** `ArticleController` : `POST /articles` (201 + `Location`), `GET /articles`, `GET /articles/{id}`.
- **Gestion centralisée des erreurs** `GestionnaireErreurs` (`@RestControllerAdvice`) au format ProblemDetail (RFC 9457) : 400 avec détail par champ, 400 pour JSON illisible sans fuite technique, 404 article introuvable.
- **Jeux de requêtes** dans `requetes/` (réutilisables pour Robot Framework et Siege).
- **Tests** : 3 types, 10 tests au total :
  - unitaires (JUnit 5 + Mockito) sur `ArticleService` : publication, rejet avec motif, article introuvable ;
  - intégration (`@DataJpaTest` + Testcontainers PostgreSQL 16 + Flyway) sur `ArticleRepository` : filtre par statut, article rejeté invisible, contrainte CHECK prix > 0 ;
  - web (`@WebMvcTest` + MockMvc) sur `ArticleController` : 201 + Location, 400 ProblemDetail sans appel au service, 404.
- `TestcontainersConfiguration` rendue publique et alignée sur `postgres:16` (même version qu'en dev et en production).
- **Page de démonstration** `static/index.html` servie par article-service (US-09) : formulaire de mise en vente (POST), liste des articles publiés (GET), erreurs 400 affichées par champ, panneau « coulisses » montrant requêtes et réponses ; affichage via `textContent` uniquement (protection XSS).

### Résultats (à compléter au fil des morceaux)
- Critère 1 ✅ : `docs/backlog.md` poussé.
- Critère 2 ✅ : log `Successfully applied 1 migration`, `flyway_schema_history` → version 1, success = t ; `/actuator/health` → UP.
- Critère 3 ✅ : `.env` absent de `git status` ; aucun mot de passe dans `application.properties`.
- Critère 4 ✅ : tentative de *mass assignment* (`id` et `statut` envoyés dans le JSON) ignorée : id attribué par la base, statut décidé par la modération.
- Critère 5 ✅ : 201 + Location à la création ; 200 sur la liste et le détail ; 404 sur `/articles/999` ; 400 sur titre manquant, prix à 0 et JSON cassé.
- Critère 6 ✅ : `.\mvnw.cmd test` → `Tests run: 10, Failures: 0, Errors: 0` (durée : … s).
- Démo : la page http://localhost:8080/ crée et affiche les articles ; un titre contenant `<img src=x onerror=...>` s'affiche comme du texte, aucun script exécuté.
- **Hypothèse de l'EXP-03 validée** → Plan A (Spring Boot) confirmé au point d'étape du 20/12, pas de bascule vers Python/FastAPI.

### Difficultés et solutions
- Conteneur `article-service-db` au statut `Exited (1)` : le fichier `.env` n'existait pas, PostgreSQL refuse de démarrer sans mot de passe → fichier créé avec `Set-Content -Encoding ASCII`, puis `docker compose down -v` et `up -d`.
- `MalformedInputException` au build : IntelliJ enregistre les `.properties` en ISO-8859-1, Maven les lit en UTF-8 → fichier réécrit sans accents ; règle : pas d'accents dans les commentaires des `.properties`, `.yaml` et `.sql`.
- Avertissements Maven `HTTP Status: 401` (dépôts optionnels de Flyway) : sans conséquence.
- Démarrage impossible « Port 8080 was already in use » : une ancienne instance de l'application tournait encore → identifiée avec `Get-NetTCPConnection -LocalPort 8080`, arrêtée.
- `docker ps` a montré que le port 5432 est occupé par `mini-erp-db-1` (autre projet) → explique le conflit de l'EXP-02.

### Décisions
- Ajout d'un front minimal (une page HTML + JavaScript servie par article-service) pour rendre la démo visible ; React écarté (coût de build et de CI, sans valeur pour le POC).
- GET /articles ne montre que les articles PUBLIE ; un prix aberrant laisse l'article EN_ATTENTE (revue humaine) au lieu de le rejeter.
- Choix d'architecture : interface `ModerationClient` (port) avec une implémentation provisoire qui accepte tout ; elle sera remplacée par l'appel HTTP à moderation-service à l'étape 4 sans modifier le service. Bénéfice : service testable avec Mockito.
- Base de dev dédiée sur le port 5434, pour pouvoir garder le bac à sable de l'EXP-02.
- Politique de tests = pyramide : beaucoup de tests unitaires rapides, quelques tests d'intégration (Testcontainers, MockMvc), peu de tests d'acceptation (Robot Framework, étape 5). Nommage `action_situation_resultat`. Chaque critère d'acceptation est tracé vers au moins un test (`docs/backlog.md`, section 6).
- Testcontainers plutôt qu'une base en mémoire (H2) : tests sur la même version de PostgreSQL qu'en production, avec les mêmes scripts Flyway.

### Temps passé
- ~ h (à compléter)
