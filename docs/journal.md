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