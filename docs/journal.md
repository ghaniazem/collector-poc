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



\### Décisions

\- Java 17 conservé : version LTS compatible Spring Boot, évite un conflit avec l'installation existante.

\- Aucune ressource Azure créée avant février pour préserver le crédit.



\### Temps passé

\- 3 h

