Pourquoi ces 4 indicateurs ?

La norme ISO/IEC 25010 (version 2023) découpe la qualité d'un logiciel en 9 caractéristiques. Pour Collector, j'en retiens 3, qui correspondent aux principaux risques d'une marketplace entre particuliers :



&#x09;Maintenabilité : une petite équipe doit pouvoir faire évoluer le produit vite et sans tout casser (2 indicateurs).

&#x09;Sécurité : paiements, données personnelles (RGPD), fraude, interdiction d'échanger des coordonnées.

&#x09;Efficacité de performance : un acheteur qui attend part chez un concurrent.

Les 4 indicateurs sont automatisés : ils sont mesurés par les outils du pipeline, pas à la main. Ils sont donc mesurés à chaque modification et servent de critères bloquants (quality gate).



\#	Caractéristique > sous-caractéristique	Indicateur	Outil	Seuil

1	Maintenabilité > Testabilité	Couverture de code	JaCoCo + SonarCloud	≥ 80 % sur le nouveau code

2	Maintenabilité > Modifiabilité	Ratio de dette technique	SonarCloud	≤ 5 % (note A)

3	Sécurité > Confidentialité, Intégrité	Vulnérabilités critiques/hautes + secrets exposés	Trivy, SonarCloud, Gitleaks	0

4	Efficacité de performance > Comportement temporel	Temps de réponse moyen + disponibilité sous charge	Siege (+ Log Analytics)	< 500 ms et ≥ 99 %



Indicateur 1 – Couverture de code

* Caractéristique ISO 25010 : Maintenabilité > Testabilité
* Définition : la part du code de production qui est réellement exécutée quand on lance les tests automatisés. Elle montre quelles parties du code sont vérifiées par au moins un test, et surtout lesquelles ne le sont pas (les « zones aveugles »).
* Formule :

&#x09;- version simple : couverture = lignes exécutées par les tests ÷ lignes exécutables × 100

&#x09;- version SonarCloud, qui combine lignes et branches (if/else) : (branches couvertes + lignes couvertes) ÷ (branches totales + lignes totales) × 100

* Outil et moment de mesure : le plugin Maven JaCoCo observe l'exécution des tests et produit un rapport à chaque mvn verify, lancé par GitHub Actions à chaque push et à chaque pull request. Le rapport est envoyé à SonarCloud, qui l'affiche et l'évalue dans la quality gate.
* Seuil : ≥ 80 % sur le nouveau code. C'est la valeur de la quality gate par défaut de SonarCloud (« Sonar way »). En dessous, la quality gate échoue et la pull request ne peut pas être fusionnée.

&#x09;- Pourquoi « nouveau code » ? On n'exige pas de rattraper tout l'historique d'un coup, mais on interdit d'ajouter du code non testé. La dette n'augmente plus.

&#x09;- Pourquoi pas 100 % ? Les derniers pourcents coûtent très cher (getters, configuration) pour très peu de bénéfice.

* Lien avec la dette technique : du code non testé, c'est de la dette cachée. Il marche peut-être aujourd'hui, mais personne ne peut le modifier sans risque, car une régression passerait inaperçue. Chaque fonctionnalité livrée sans tests augmente le coût des évolutions futures : c'est « l'intérêt » de la dette. Une couverture élevée permet de refactorer, donc de rembourser la dette en toute confiance.
* Pourquoi pour Collector : les règles métier critiques doivent être protégées contre les régressions : le calcul de la commission de 5 %, le refus des descriptions contenant un email ou un téléphone, le signalement des prix aberrants. Une erreur sur la commission, c'est une perte d'argent directe. Une erreur sur la modération, c'est un risque de fraude.
* Limite, à anticiper à l'oral : une couverture élevée ne garantit pas que les tests sont bons. Un test sans vérification (assert) « couvre » du code sans rien contrôler. C'est pour cela que la politique de tests impose le schéma Arrange / Act / Assert et une revue de code des tests. Piste d'amélioration : le mutation testing (PIT), qui vérifie que les tests détectent des erreurs volontairement introduites.
* Valeur mesurée : (janvier : capture SonarCloud, couverture d'article-service et de moderation-service)



Indicateur 2 – Ratio de dette technique

* Caractéristique ISO 25010 : Maintenabilité > Modifiabilité (et Analysabilité)
* Définition : l'estimation du temps nécessaire pour corriger tous les défauts de maintenabilité du code (code smells : méthodes trop longues, duplications, complexité excessive, mauvaises pratiques), rapportée au temps qu'il a fallu pour écrire ce code. Il dit quelle part de l'effort de développement serait nécessaire pour « remettre le code au propre ».
* Formule : ratio de dette = coût de remédiation ÷ coût de développement × 100

&#x09;- coût de remédiation : somme des temps de correction estimés par SonarCloud pour chaque code smell

&#x09;- coût de développement : nombre de lignes de code × 30 minutes (valeur par défaut de SonarCloud)

&#x09;- exemple : 2 000 lignes → 1 000 h de développement estimées ; 40 h de corrections → ratio de 4 %, donc note A

* Outil et moment de mesure : SonarCloud, à chaque analyse lancée par GitHub Actions (push et pull request). Le résultat apparaît sous forme de note de maintenabilité.
* Seuil : ≤ 5 %, soit la note A sur le nouveau code (barème SonarCloud : A ≤ 5 %, B 6-10 %, C 11-20 %, D 21-50 %, E > 50 %). Une note inférieure à A sur le nouveau code fait échouer la quality gate.
* Lien avec la dette technique : c'est la mesure directe de la dette, exprimée en temps, donc en argent. Elle rend visible ce qui ne se voit pas dans une démo : un code qui fonctionne mais qui sera lent et coûteux à faire évoluer. Elle sert aussi à piloter le remboursement : SonarCloud liste les défauts, on peut en planifier la correction (par exemple 10 à 20 % du temps de chaque sprint).
* Pourquoi pour Collector : c'est une start-up avec une petite équipe et une feuille de route chargée (chat, notifications, paiement, i18n, détection de fraude). Si la dette s'accumule dès le POC, chaque nouvelle fonctionnalité coûtera plus cher. Le ratio permet à la Lead Developer d'arbitrer avec des chiffres devant la direction, entre nouvelles fonctionnalités et remboursement de la dette.
* Limite, à anticiper à l'oral : c'est une estimation basée sur des règles génériques. Elle ne voit pas les problèmes d'architecture (mauvais découpage des services, par exemple). On la complète donc par les revues de code et les décisions d'architecture documentées.
* Valeur mesurée : (janvier : capture SonarCloud, ratio de dette et note de maintenabilité)



Indicateur 3 – Vulnérabilités critiques/hautes et secrets exposés



* Caractéristique ISO 25010 : Sécurité > Confidentialité et Intégrité (et Résistance, dans la version 2023)
* Définition : le nombre de failles de sécurité connues, de gravité critique ou haute, présentes dans le POC à trois endroits : le code écrit par l'équipe, les bibliothèques utilisées (dépendances Maven) et l'image Docker (système de base). S'y ajoute le nombre de secrets (mots de passe, clés d'API, tokens) écrits en clair dans le dépôt Git.
* Formule : nombre de vulnérabilités CRITICAL + HIGH (Trivy : dépendances et image ; SonarCloud : code) + nombre de secrets détectés (Gitleaks)
* Outil et moment de mesure, dans GitHub Actions à chaque push et pull request :

&#x09;- Gitleaks : analyse le code et l'historique Git à la recherche de secrets

&#x09;- SonarCloud (SAST, analyse statique) : vulnérabilités et security hotspots dans notre code

&#x09;- Trivy : vulnérabilités connues (CVE) dans les dépendances et dans l'image Docker construite, avec l'option --severity CRITICAL,HIGH --exit-code 1 pour faire échouer le pipeline

* Seuil : 0. Toute vulnérabilité critique ou haute, ou tout secret détecté, bloque le pipeline : l'image n'est pas publiée ni déployée. Les vulnérabilités moyennes et faibles sont tracées dans le backlog. Délais de correction proposés : critique < 48 h, haute < 7 jours, moyenne au sprint suivant.
* Lien avec la dette technique : une faille connue et non corrigée, c'est de la dette de sécurité, avec les intérêts les plus élevés : son coût peut exploser d'un coup (fuite de données, amende RGPD, perte de confiance des utilisateurs). Les dépendances vieillissent aussi : une bibliothèque saine aujourd'hui peut recevoir une CVE demain. Le scan continu rend cette dette visible dès qu'elle apparaît.
* Pourquoi pour Collector : la marketplace manipule des données personnelles (acheteurs, vendeurs), des paiements par carte, et doit lutter contre la fraude. La confiance est son actif principal. Le principe DevSecOps « shift left » s'applique : on détecte les failles au moment du commit, quand elles coûtent le moins cher à corriger, et pas en production. Cet indicateur alimente directement l'audit de sécurité et le plan de remédiation de la phase 3.
* Limite, à anticiper à l'oral : les scanners ne trouvent que les failles connues (CVE) et certains motifs de code. Ils ne voient pas une erreur de logique, par exemple un vendeur qui pourrait modifier l'annonce d'un autre. On les complète donc par les tests d'autorisation (Keycloak, rôles) et par l'audit manuel.
* Valeur mesurée : (janvier-février : rapports Trivy, Gitleaks et SonarCloud du pipeline)



Indicateur 4 – Temps de réponse et disponibilité sous charge



* Caractéristique ISO 25010 : Efficacité de performance > Comportement temporel (et Fiabilité > Disponibilité)
* Définition : le temps moyen que met l'API pour répondre à une requête quand plusieurs utilisateurs l'appellent en même temps, et la proportion de requêtes qui réussissent pendant ce test. On mesure le parcours le plus fréquent : la consultation du catalogue (GET /articles).
* Formule :

&#x09;- temps de réponse moyen = somme des temps de réponse ÷ nombre de requêtes

&#x09;- disponibilité = requêtes réussies ÷ requêtes totales × 100

* Outil et moment de mesure :

&#x09;- Siege, sur l'environnement déployé dans Azure Container Apps, avant chaque mise en production importante et pour la démo : par exemple siege -c 50 -t 1M https://<url>/articles (50 utilisateurs simultanés pendant 1 minute). 	Siege affiche directement Availability, Response time (moyenne), Longest transaction et Failed transactions.

&#x09;- Log Analytics (Azure), en complément pour observer les mêmes mesures en continu, hors test de charge.

* Seuil : temps de réponse moyen < 500 ms et disponibilité ≥ 99 % pour 50 utilisateurs simultanés. Ce sont des seuils raisonnables pour un POC sur une petite infrastructure : au-delà d'environ 1 seconde, un utilisateur ressent l'attente. À réviser avec des objectifs de production quand le trafic réel sera connu.
* Lien avec la dette technique : les problèmes de performance sont souvent de la dette invisible en développement, qui n'apparaît que sous charge : une requête qui charge toute la table, un index manquant, le problème « N+1 » de JPA (une requête SQL par article au lieu d'une seule). Mesurer tôt, c'est repérer cette dette avant qu'elle coûte cher, le jour d'un pic de trafic (soldes, sortie d'une collection très attendue).
* Pourquoi pour Collector : sur une marketplace, la lenteur fait fuir les acheteurs, et donc la commission de 5 %. Les annonces d'objets rares attirent des pics de visites brusques. Ce test donne aussi une base chiffrée pour dimensionner l'infrastructure Azure (nombre de répliques, autoscaling).
* Limite, à anticiper à l'oral : Siege donne une moyenne, qui peut cacher quelques requêtes très lentes. C'est pourquoi on regarde aussi la Longest transaction. En production, on suivrait plutôt le 95e percentile (le temps sous lequel répondent 95 % des requêtes). Les résultats dépendent aussi de l'environnement de test (offre gratuite Azure, réseau du poste qui lance Siege) : il faut noter ces conditions dans le protocole.
* Valeur mesurée : (février-mars : sortie Siege sur Azure, avant/après une éventuelle optimisation)

