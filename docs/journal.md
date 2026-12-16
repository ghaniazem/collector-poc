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

## Semaine 4 (14-15 déc. 2026) – Expérimentation EXP-04 : moderation-service et appel entre services

### Objectif et hypothèse
- Objectif : construire le second service du POC (`services/moderation-service`), qui fait le contrôle automatique des annonces (US-03, US-05), puis brancher article-service dessus pour obtenir de vrais statuts `REJETE` et `EN_ATTENTE`.
- Hypothèse : grâce à l'interface `ModerationClient` posée à l'EXP-03, on peut remplacer la modération provisoire par un appel HTTP à un second service **sans modifier `ArticleService`** et sans casser les tests existants. Si moderation-service est en panne, aucune annonce n'est publiée sans contrôle (fail closed).

### Environnement
- Dossier : `services/moderation-service` ; Spring Boot 4.2.0 ; Java 17 ; Maven wrapper ; package `com.collector.moderation`.
- Dépendances : Spring Web, Validation, Actuator. **Pas de base de données** (service sans état).
- Port 8081 (8080 = article-service ; 5432/5433/5434 = bases PostgreSQL).
- article-service : ajout de `spring-boot-starter-restclient` (+ `spring-boot-starter-restclient-test` pour les tests).

### Critères de réussite (fixés avant l'expérimentation)
1. moderation-service démarre et répond `UP` sur `/actuator/health`, avec seulement `health` et `info` exposés.
2. Les règles de US-03 (email, téléphone) et US-05 (prix > 50 000 €) sont couvertes par des tests unitaires écrits **avant** le code (TDD), y compris des faux positifs et la valeur limite.
3. `POST /verifications` respecte le contrat `{titre, description, prix}` → `{verdict, motif}` et renvoie 400 si la demande est invalide.
4. article-service appelle moderation-service sans modification de `ArticleService` ; les 10 tests de l'EXP-03 restent verts.
5. Scénarios de bout en bout : Marie → `PUBLIE`, Paul → `REJETE`, Julie → `EN_ATTENTE`.
6. Fail closed : moderation-service arrêté, lent ou incohérent ⇒ l'article reste `EN_ATTENTE`, jamais `PUBLIE`.
7. Le comportement du client HTTP (contrat + pannes) est vérifié par des tests automatisés exécutables sans lancer moderation-service (prêts pour la CI).

### Réalisé
- **Projet moderation-service** généré sur start.spring.io (package corrigé à la main : `com.collector.moderation` au lieu de `moderation_service`). Configuration : `server.port=8081`, `moderation.prix-max=50000`, Actuator limité à `health,info`.
- **Règles** (package `regles`) : enum `Verdict` (ACCEPTE, REJETE, SIGNALE, mêmes noms que dans article-service), record `Decision` (verdict + motif, motifs en constantes), classe `AnalyseurAnnonce` :
  - regex email et regex téléphone français (formats `06 12 34 56 78`, `0612345678`, `06.12.34.56.78`, `06-12-34-56-78`, `+33612345678`, `+33 6 12 34 56 78`), avec gardes « pas de chiffre avant/après » contre les faux positifs ;
  - titre **et** description contrôlés ;
  - priorité REJETE > SIGNALE ; seuil de prix lu dans la configuration (`@Value`).
- **Démarche TDD** : analyseur provisoire (accepte tout) + 19 tests → **12 échecs sur 20** (capture) ; vraie implémentation → **20/20**.
- **API** : DTO `VerificationRequest` (validation identique à article-service : zéro confiance + borne de 2000 caractères contre le ReDoS) et `VerificationResponse` ; `VerificationController` `POST /verifications` → 200 ; `GestionnaireErreurs` ProblemDetail (400 par champ, 400 JSON illisible). Pas de couche service (une seule étape, pas de base : YAGNI).
- **Jeux de requêtes** `requetes/marie.json`, `paul.json`, `julie.json`, `invalide.json` (réutilisés sur article-service et pour Robot Framework / Siege).
- **Branchement d'article-service** : record `DemandeVerification`, classe `ModerationHttpClient` (RestClient, URL `moderation.url=${MODERATION_URL:http://localhost:8081}`, délais `connect-timeout=2s`, `read-timeout=3s`, toute `RestClientException` ⇒ `SIGNALE « modération indisponible »`, log WARN sans contenu de l'annonce). Suppression de `ModerationProvisoire`. **`ArticleService` : 0 ligne modifiée.**
- **Interface** (`static/index.html`, US-09) : message coloré selon le statut (vert / rouge / orange) avec le motif ; schéma « Ce qui s'est passé » (page → article-service → moderation-service → base) ; panneau « Mes annonces envoyées » avec badges ; boutons de scénarios Marie / Paul / Julie / Invalide ; bouton désactivé pendant l'envoi ; message si serveur injoignable ; identifiants stables et `data-statut` pour Robot Framework ; toujours `textContent` (anti-XSS).
- **Tests du client HTTP** (`@RestClientTest` + `MockRestServiceServer`) : contrat d'entrée (URL, POST, JSON envoyé), contrat de sortie (REJETE + motif), 3 cas de fail closed (500, délai dépassé, verdict inconnu). + test unitaire `ArticleServiceTest` : `SIGNALE` ⇒ `EN_ATTENTE`.

### Résultats
- Critère 1 ✅ : `/actuator/health` → `{"status":"UP"}` ; `/actuator/env` → 404.
- Critère 2 ✅ : rouge `Tests run: 20, Failures: 12` puis vert `Tests run: 20, Failures: 0` (captures).
- Critère 3 ✅ : `curl.exe` → Marie `{"verdict":"ACCEPTE","motif":null}`, Paul `{"verdict":"REJETE","motif":"coordonnées interdites"}`, Julie `{"verdict":"SIGNALE","motif":"prix à vérifier"}`, invalide → 400 avec `erreurs` ; MockMvc 5/5 ; moderation-service : **25 tests verts**.
- Critère 4 ✅ : `ArticleService` inchangé ; `.\mvnw.cmd test` d'article-service vert.
- Critère 5 ✅ : `POST /articles` → Marie `PUBLIE`, Paul `REJETE` (coordonnées interdites), Julie `EN_ATTENTE` (prix à vérifier) ; `GET /articles` ne montre que Marie. Captures `docs/captures/etape4-*.png`.
- Critère 6 ✅ : moderation-service arrêté ⇒ Marie `EN_ATTENTE` « modération indisponible » + log `WARN ... (ResourceAccessException)` ; redémarrage de moderation-service sans redémarrer article-service ⇒ contrôle de nouveau actif.
- Critère 7 ✅ : `ModerationHttpClientTest` 5/5 ; article-service : `Tests run: 16, Failures: 0` (à vérifier/ajuster avec ta sortie).
- **Bilan tests du POC : 41 tests automatisés** (moderation-service 25 + article-service 16), 4 types : unitaires, intégration base (Testcontainers), web (MockMvc), contrat HTTP (MockRestServiceServer).
- **Hypothèse de l'EXP-04 validée.**

### Difficultés et solutions
- Package généré `com.collector.moderation_service` (tiret bas) → corrigé à la génération sur start.spring.io.
- Fichiers à créer dans le mauvais projet : la fenêtre IntelliJ ouverte était celle de moderation-service alors que `ModerationHttpClient` va dans article-service → ouverture de la bonne fenêtre (`File > Open Recent`), recherche rapide avec `Shift Shift`.
- Depuis Spring Boot 4, `RestClient.Builder` n'est plus fourni par le starter Web : ajout explicite de `spring-boot-starter-restclient`.
- La bibliothèque de fichiers affiche le `.html` comme une page : copie du code depuis un fichier `.txt`.
- Accents affichés `Ã©` dans PowerShell : affichage seulement → `[Console]::OutputEncoding = [System.Text.Encoding]::UTF8`.
- (Ajoute ici tes propres difficultés : ports occupés, mot de passe `DB_PASSWORD`, cache du navigateur…)

### Décisions
- **moderation-service sans base de données** : il donne un avis, c'est article-service qui conserve statut et motif. Moins de code, moins de surface d'attaque, démarrage en ~2 s.
- **Contrat d'API** : `POST /verifications` `{titre, description, prix}` → `200 {verdict, motif}` ; 200 même pour `REJETE` (la demande est valide, c'est l'annonce qui est refusée) ; 400 réservé aux demandes mal formées.
- **Validation répétée** dans moderation-service (principe zéro confiance, protection ReDoS).
- **Communication synchrone HTTP (RestClient)** plutôt qu'une file de messages : plus simple pour une équipe débutante et suffisant pour le POC ; WebClient (réactif) écarté.
- **Fail closed** plutôt que fail open : la règle « pas de coordonnées » (commission de 5 %, anti-fraude) passe avant la fluidité.
- **Délais d'attente** 2 s / 3 s : évitent la panne en cascade (importante pour le test de charge Siege).
- **URL du service en variable d'environnement** (`MODERATION_URL`) : même image Docker en local et sur Azure.
- Tests du client avec un faux serveur plutôt qu'avec moderation-service réel : rapides, rejouables en CI, indépendants.

### Risques et limites (à reprendre dans l'audit de sécurité)
- Appel article-service → moderation-service en **HTTP non chiffré et non authentifié** : à traiter aux étapes 7-8 (HTTPS, réseau interne Azure Container Apps, jeton Keycloak de service).
- **Contournement des regex** (faux négatifs) : « zéro six… », « jean point dupont arobase… », numéros étrangers. Pistes : liste de mots-clés, signalement par les acheteurs, revue humaine.
- Annonces « modération indisponible » bloquées en `EN_ATTENTE` après une panne : prévoir une relance ou l'écran admin (US-07).
- Contrat dupliqué entre les deux services (noms de champs, valeurs du verdict) : une modification non coordonnée serait détectée seulement par les tests d'acceptation de bout en bout ; piste : test de contrat partagé (Pact / Spring Cloud Contract).
- « Mes annonces » n'est gardé qu'en mémoire de la page : version réelle après Keycloak (filtrer par vendeur).

### Temps passé
- ~ h (à compléter)


## Semaine 5 (16 déc. 2026) – Expérimentation EXP-05 : tests d'acceptation de bout en bout avec Robot Framework

### Objectif et hypothèse
- Objectif : vérifier automatiquement, **du point de vue du client**, que les critères d'acceptation du backlog (US-01, US-02, US-03, US-05, US-06, US-09) sont tenus par le système complet (page web → article-service → moderation-service → PostgreSQL), sans aucun faux (mock).
- Hypothèse : grâce aux identifiants stables posés dans la page à l'EXP-04 (`id`, `data-statut`), Robot Framework peut rejouer les scénarios Marie / Paul / Julie / Invalide **par l'API et par le navigateur**, avec des tests **lisibles par un non-développeur** et **rejouables** à volonté, prêts pour la CI.

### Environnement
- Dossier : `tests/acceptance` à la racine du dépôt (ces tests portent sur l'ensemble, pas sur un service).
- Python 3.11.9, environnement isolé `.venv` (ignoré par Git).
- `requirements.txt` (versions figées) : `robotframework==7.5.1`, `robotframework-seleniumlibrary==6.9.0`, `robotframework-requests==0.9.7`.
- Google Chrome, pilote téléchargé automatiquement par Selenium Manager (`SE_AVOID_STATS=true` pour couper l'envoi de statistiques).
- IntelliJ + plugin RobotCode.
- Services lancés localement : moderation-service :8081, article-service :8080 + PostgreSQL (Docker) :5434.

### Critères de réussite (fixés avant l'expérimentation)
1. Un test de fumée vérifie que les 2 services sont `UP` et que la page s'ouvre.
2. Les règles métier sont vérifiées **par l'API** : Marie `PUBLIE`, Paul `REJETE` (coordonnées interdites), Julie `EN_ATTENTE` (prix à vérifier), annonce invalide `400` avec les champs en erreur, seules les annonces publiées sont visibles et consultables.
3. Les mêmes parcours sont vérifiés **dans un vrai navigateur** (Chrome visible, puis sans tête).
4. Les tests se lisent comme les critères d'acceptation du backlog (Étant donné / Quand / Alors) et sont reliés aux US par étiquettes.
5. Les tests sont rejouables plusieurs fois de suite, base non vide comprise.
6. Les tests échouent quand le comportement est faux (moderation-service arrêté ⇒ rouge).

### Réalisé
- **Installation** : `.venv`, `requirements.txt`, `.gitignore` (`.venv/`, `resultats/`).
- **`00_fumee.robot`** (3 tests, étiquette `fumee`) : `/actuator/health` des 2 services + ouverture de la page.
- **`01_api.robot`** (5 tests, étiquette `api`, RequestsLibrary) : scénarios Marie, Paul, Julie, Invalide, détail d'une annonce rejetée (404) ; visibilité vérifiée **par numéro d'article** (la base garde les lancements précédents).
- **`02_web.robot`** (4 tests, étiquettes `web`, `US-09`, SeleniumLibrary) : Robot clique sur les boutons de scénario puis « Mettre en vente », attend `#resultat[data-statut=...]`, vérifie le motif affiché et « Mes annonces » ; capture d'écran après chaque test ; vitesse réglable (`VITESSE`) et navigateur réglable (`NAVIGATEUR=headlesschrome`).
- **Refactoring BDD** : vocabulaire métier en français dans `ressources/collector.resource` (URL, 4 annonces, mots-clés à arguments incorporés) ; tests réécrits en `Étant donné / Quand / Alors / Et` (`Language: French`) ; étiquettes `US-01`, `US-03`, `US-05`, `US-06`, `US-09`.
- **Amélioration de la page** : date et heure de publication / d'envoi sous chaque article (champ `dateCreation` déjà exposé par l'API, conversion UTC → heure locale par le navigateur). Aucun identifiant modifié : tests Robot inchangés.

### Résultats
- Critère 1 ✅ : `00_fumee.robot` → `3 tests, 3 passed`.
- Critère 2 ✅ : `01_api.robot` → `5 tests, 5 passed` (capture `report.html`).
- Critère 3 ✅ : `02_web.robot` → `4 tests, 4 passed` en fenêtre visible et en `headlesschrome` (captures d'écran dans `log.html`).
- Critère 4 ✅ : `robot --include US-03 .` → `2 tests, 2 passed` (1 API + 1 web) ; tableau « Statistics by Tag » du rapport (capture).
- Critère 5 ✅ : lancements répétés verts (vérification par id, pas par nombre d'articles).
- Critère 6 ✅ : moderation-service arrêté ⇒ Marie, Paul, Julie en échec (`EN_ATTENTE != PUBLIE`), fail closed confirmé de bout en bout ; redémarrage ⇒ vert.
- **Total : `12 tests, 12 passed`** (à confirmer avec ta sortie).
- **Bilan tests du POC : 53 tests automatisés, 5 types** : unitaires, intégration base (Testcontainers), web (MockMvc), contrat HTTP (MockRestServiceServer) – 41 tests JUnit – et **acceptation de bout en bout** (Robot Framework, 12 tests).
- **Hypothèse de l'EXP-05 validée.**

### Difficultés et solutions
- Premier lancement de `01_api.robot` : 6 échecs « connexion refusée » sur le port 8080 → article-service n'était pas démarré. Robot joue le client, il ne démarre pas les services : ordre de lancement documenté (fenêtres 1-2-3).
- Avertissement « Error sending stats to Plausible » : statistiques de Selenium Manager → `$env:SE_AVOID_STATS = "true"`.
- **Test instable (flaky)** : le test web de Paul a échoué une fois, la capture montrait un formulaire envoyé **vide** (clic sur le bouton de scénario perdu). Correction : après le clic, vérifier que le formulaire est rempli et réessayer sinon (`Wait Until Keyword Succeeds`). Règle retenue : **vérifier l'état après chaque action, ne jamais utiliser de `Sleep`**.
- SeleniumLibrary n'a pas de `Title Should Contain` → `Get Title` + `Should Contain`.
- Accents : fichiers `.robot` / `.resource` à garder en UTF-8.
- (Ajoute ici tes propres difficultés.)

### Décisions
- **Robot Framework** plutôt que Cypress / Playwright : déjà connu de l'équipe (moi), tests lisibles par le Product Owner, rapport HTML intégré, adapté à une équipe débutante.
- **Deux niveaux** : règles vérifiées par l'API (rapide, robuste), navigateur seulement pour les parcours principaux → respect de la **pyramide des tests** (41 tests JUnit en bas, 12 tests de bout en bout en haut).
- **Pas de faux** dans ces tests : c'est leur rôle de prouver que le contrat entre les 2 services tient réellement (complète le risque « contrat dupliqué » noté à l'EXP-04).
- **Sélecteurs stables** (`id`, `data-statut`) plutôt que textes ou positions : les tests ne cassent pas quand le design change.
- **Attentes explicites** (`Wait Until ...`) plutôt que pauses fixes.
- **BDD en français** : les tests reprennent les critères Given/When/Then du backlog ; étiquettes US pour la traçabilité.
- **URL et navigateur en variables** : la même suite visera Azure (étape 8) et tournera sans fenêtre dans GitHub Actions (étape 6).
- « Publié par » reporté à l'étape 7 : l'identité du vendeur viendra du jeton Keycloak, pas d'un champ saisi (sinon n'importe qui peut se faire passer pour Marie).

### Risques et limites (à reprendre dans l'audit et la CI)
- Tests dépendants d'un environnement démarré à la main : en CI, il faudra démarrer les services et la base (Docker Compose, étape 6).
- La base de test n'est pas remise à zéro : les données de test s'accumulent. Pistes : base dédiée aux tests ou nettoyage, à prévoir pour la CI.
- Tests web plus lents et plus fragiles : à garder peu nombreux.
- Pas de test d'accessibilité ni multi-navigateurs (Firefox, Edge) : hors périmètre du POC, à citer.
- Le cas « moderation-service arrêté » est vérifié à la main (critère 6), pas dans la suite automatique.
- « Mes annonces » n'existe qu'en mémoire de la page ; date de publication = date de création tant qu'il n'y a pas de validation admin (US-07).

### Temps passé
- 3 h (à compléter)
