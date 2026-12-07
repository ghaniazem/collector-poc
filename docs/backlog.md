# Backlog du POC Collector — « Mettre en vente un article avec contrôle automatique »

> Fichier à placer dans `docs/backlog.md` du dépôt collector-poc.
> Version 1.1 — 7 déc. 2026 (ajout du front minimal) — auteure : Lead Developer (ghania)

## 1. Périmètre du POC

Le POC démontre **une seule fonctionnalité métier** de bout en bout :
un vendeur met un article en vente, l'article est contrôlé automatiquement,
puis il est publié (visible par tous) ou rejeté.

Deux services :

| Service | Rôle |
|---|---|
| article-service | reçoit les annonces (`POST /articles`), les stocke, les expose (`GET /articles`) |
| moderation-service | analyse la description et le prix, renvoie une décision |
| front de démonstration | une page HTML + JavaScript servie par article-service (`/index.html`) : formulaire de mise en vente + liste des articles publiés |

Le front est volontairement minimal : pas de framework (ni React ni build npm), un seul fichier
HTML dans `src/main/resources/static/`. Il sert à **voir** la fonctionnalité pendant la démo ;
toute la logique (validation, contrôle, statut) reste dans les services, testée côté API.

Cycle de vie d'un article :

```
           POST /articles
                 │
                 ▼
          ┌─────────────┐   contrôle OK            ┌─────────┐
          │ EN_ATTENTE  │ ───────────────────────► │ PUBLIE  │
          └─────────────┘                          └─────────┘
                 │  email / téléphone détecté      ┌─────────┐
                 └───────────────────────────────► │ REJETE  │
                                                   └─────────┘
```

Hors périmètre : paiement, chat, notifications, front-end complet (navigation, design, comptes), i18n.

## 2. Priorisation (méthode MoSCoW)

- **Must** : indispensable pour la démo du 12 mars.
- **Should** : important, fait si le temps le permet avant février.
- **Could** : bonus.
- **Won't** : explicitement exclu du POC (cité à l'oral pour montrer qu'on a fait un choix).

| ID | User story (résumé) | Priorité | Service | Étape prévue |
|---|---|---|---|---|
| US-01 | Mettre un article en vente | Must | article | 3 |
| US-02 | Consulter les articles publiés | Must | article | 3 |
| US-03 | Rejeter une description contenant email/téléphone | Must | moderation | 4 |
| US-04 | Réserver la mise en vente aux vendeurs authentifiés | Must | article + Keycloak | 6-7 |
| US-05 | Signaler un prix aberrant | Should | moderation | 4 |
| US-06 | Consulter le détail d'un article | Should | article | 3 |
| US-07 | Lister les articles signalés (admin) | Could | article | si temps |
| US-09 | Mettre en vente et voir les articles depuis une page web | Should | front (dans article-service) | 3 (fin) puis 7 (connexion Keycloak) |
| US-08 | Payer un article | Won't | — | — |

## 3. User stories détaillées

### US-01 — Mettre un article en vente (Must)

**En tant que** vendeur,
**je veux** publier une annonce avec un titre, une description et un prix,
**afin de** proposer mon objet de collection aux acheteurs.

Critères d'acceptation :

- **CA1 — annonce valide**
  Étant donné un vendeur et une annonce avec un titre (3 à 100 caractères), une description (10 à 2000 caractères) et un prix > 0
  Quand il envoie `POST /articles`
  Alors la réponse est **201 Created** avec l'article créé (id, statut `EN_ATTENTE`) et l'en-tête `Location: /articles/{id}`

- **CA2 — champ obligatoire manquant**
  Étant donné une annonce sans titre
  Quand le vendeur envoie `POST /articles`
  Alors la réponse est **400 Bad Request** avec un message indiquant le champ en erreur
  Et aucun article n'est enregistré

- **CA3 — prix invalide**
  Étant donné une annonce avec un prix à 0 ou négatif
  Quand le vendeur envoie `POST /articles`
  Alors la réponse est **400 Bad Request**

### US-02 — Consulter les articles publiés (Must)

**En tant que** visiteur (connecté ou non),
**je veux** voir la liste des articles en vente,
**afin de** trouver un objet qui m'intéresse.

- **CA1 — seuls les articles publiés sont visibles**
  Étant donné un article `PUBLIE`, un article `EN_ATTENTE` et un article `REJETE`
  Quand j'envoie `GET /articles`
  Alors la réponse est **200 OK** et ne contient **que** l'article `PUBLIE`

- **CA2 — liste vide**
  Étant donné aucun article publié
  Quand j'envoie `GET /articles`
  Alors la réponse est **200 OK** avec une liste vide `[]`

- **CA3 — accès public**
  Étant donné un visiteur sans jeton d'authentification
  Quand il envoie `GET /articles`
  Alors la réponse est **200 OK** (pas de 401)

### US-03 — Rejeter les coordonnées personnelles (Must)

**En tant que** administrateur de Collector,
**je veux** que les annonces contenant un email ou un numéro de téléphone soient rejetées automatiquement,
**afin d'** empêcher les transactions hors plateforme (perte de la commission de 5 %, risque de fraude).

- **CA1 — email détecté**
  Étant donné une description contenant `jean.dupont@mail.fr`
  Quand l'annonce est contrôlée
  Alors l'article passe au statut `REJETE` avec le motif « coordonnées interdites »

- **CA2 — téléphone détecté**
  Étant donné une description contenant `06 12 34 56 78` ou `+33612345678`
  Quand l'annonce est contrôlée
  Alors l'article passe au statut `REJETE`

- **CA3 — description propre**
  Étant donné une description sans email ni téléphone et un prix normal
  Quand l'annonce est contrôlée
  Alors l'article passe au statut `PUBLIE`

### US-04 — Mise en vente réservée aux vendeurs (Must)

**En tant que** responsable de la plateforme,
**je veux** que seul un utilisateur authentifié avec le rôle `vendeur` puisse créer une annonce,
**afin d'** éviter les annonces anonymes et frauduleuses.

- **CA1** Étant donné une requête `POST /articles` sans jeton → Alors **401 Unauthorized**
- **CA2** Étant donné un jeton Keycloak valide sans rôle `vendeur` → Alors **403 Forbidden**
- **CA3** Étant donné un jeton Keycloak valide avec rôle `vendeur` → Alors **201 Created**

### US-05 — Signaler un prix aberrant (Should)

**En tant que** administrateur,
**je veux** que les annonces au prix anormalement élevé soient signalées,
**afin de** vérifier manuellement les tentatives d'arnaque.

- **CA1** Étant donné une annonce à plus de 50 000 € → Quand elle est contrôlée → Alors elle reste `EN_ATTENTE` avec le motif « prix à vérifier » (pas publiée automatiquement)
- **CA2** Étant donné une annonce à 49,99 € → Alors elle n'est pas signalée

### US-06 — Consulter le détail d'un article (Should)

**En tant que** visiteur, **je veux** voir le détail d'un article, **afin de** décider de l'acheter.

- **CA1** Étant donné un article `PUBLIE` d'id 1 → Quand `GET /articles/1` → Alors **200 OK** avec titre, description, prix
- **CA2** Étant donné aucun article d'id 999 → Quand `GET /articles/999` → Alors **404 Not Found** avec un message clair
- **CA3** Étant donné un article `REJETE` d'id 2 → Quand `GET /articles/2` → Alors **404 Not Found** (on ne révèle pas les annonces rejetées)

### US-07 — Lister les articles signalés (Could)

**En tant que** administrateur, **je veux** lister les articles `EN_ATTENTE` et `REJETE` avec leur motif, **afin de** traiter les cas litigieux.

- **CA1** Étant donné un jeton avec rôle `admin` → Quand `GET /admin/articles` → Alors **200 OK** avec les articles non publiés
- **CA2** Étant donné un jeton `vendeur` → Alors **403 Forbidden**

### US-09 — Page web de démonstration (Should)

**En tant que** vendeur,
**je veux** remplir un formulaire dans mon navigateur et voir le résultat,
**afin de** mettre un article en vente sans outil technique (Postman, curl).

- **CA1 — affichage de la liste**
  Étant donné deux articles `PUBLIE`
  Quand j'ouvre `/index.html`
  Alors je vois leurs titres et prix

- **CA2 — mise en vente réussie**
  Étant donné un formulaire rempli correctement
  Quand je clique sur « Mettre en vente »
  Alors un message affiche « Article créé, statut : EN_ATTENTE » (puis PUBLIE ou REJETE une fois la modération branchée)

- **CA3 — erreur de saisie**
  Étant donné un formulaire avec un prix à 0
  Quand je clique sur « Mettre en vente »
  Alors le message d'erreur renvoyé par l'API (400) s'affiche sous le formulaire

- **CA4 — pas d'injection de code (sécurité)**
  Étant donné un article dont le titre contient `<script>alert(1)</script>`
  Quand la liste s'affiche
  Alors le texte apparaît tel quel et aucun script ne s'exécute (affichage via `textContent`, jamais `innerHTML`)

Pourquoi « Should » et pas « Must » : le jury évalue d'abord l'API, les tests et la chaîne CI/CD.
Le front est fait une fois l'API stable (fin de l'étape 3), pour éviter de mettre en danger le point d'étape du 20 décembre.

## 4. Exigences non fonctionnelles (liées aux indicateurs ISO 25010)

| ID | Exigence | Indicateur (docs/qualite) |
|---|---|---|
| ENF-01 | Couverture de tests ≥ 80 % sur le nouveau code | Maintenabilité |
| ENF-02 | Ratio de dette technique ≤ 5 % (note A SonarCloud) | Maintenabilité |
| ENF-03 | 0 vulnérabilité critique/haute, 0 secret dans le dépôt | Sécurité |
| ENF-04 | `GET /articles` < 500 ms en moyenne, ≥ 99 % de succès à 50 utilisateurs (Siege) | Efficacité de performance / Fiabilité |
| ENF-05 | Toutes les communications en HTTPS | Sécurité |

## 5. Définition de « terminé » (Definition of Done)

Une user story est terminée quand :
1. le code est sur `main` via une Pull Request relue ;
2. chaque critère d'acceptation est couvert par au moins un test automatisé (JUnit/MockMvc ou Robot Framework) ;
3. le pipeline CI est vert (build, tests, SonarCloud, Gitleaks, Trivy) ;
4. la documentation (README / journal) est à jour.

## 6. Traçabilité critères → tests (à compléter au fil de l'eau)

| Critère | Test automatisé |
|---|---|
| US-01 CA1 | `ArticleControllerTest.creer_renvoie201` |
| US-01 CA2 | `ArticleControllerTest.creer_sansTitre_renvoie400` |
| US-02 CA1 | `ArticleRepositoryTest.findByStatut_neRenvoieQueLesPublies` |
| US-06 CA2 | `ArticleServiceTest.trouver_idInconnu_leveException` |
| US-09 CA1-CA4 | test d'acceptation Robot Framework + SeleniumLibrary (étape 5) |
| … | … |
